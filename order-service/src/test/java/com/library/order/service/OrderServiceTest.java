package com.library.order.service;

import com.library.order.dto.BookAvailabilityResponse;
import com.library.order.dto.OrderCreateRequest;
import com.library.order.dto.OrderResponse;
import com.library.order.exception.OrderException;
import com.library.order.model.Order;
import com.library.order.repository.OrderRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestTemplate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// Unit-тест OrderService без запуска Spring
@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock private OrderRepository orderRepository;
    @Mock private RestTemplate restTemplate;

    @InjectMocks private OrderService orderService;

    private OrderCreateRequest request;

    @BeforeEach
    void setup() {
        request = new OrderCreateRequest();
        request.setUserId(1L);
        request.setBookId(10L);
        request.setDays(5);
    }

    @Test
    void createOrder_ShouldSaveAndNotify_WhenBookAvailable() {
        // given: book-service вернул, что книга доступна
        BookAvailabilityResponse br = new BookAvailabilityResponse(true);
        when(restTemplate.getForObject(
                eq("http://book-service:8082/api/books/{id}/availability"),
                eq(BookAvailabilityResponse.class),
                eq(10L))
        ).thenReturn(br);
        when(orderRepository.save(any(Order.class))).thenAnswer(i -> {
            Order o = i.getArgument(0);
            o.setId(100L);
            return o;
        });

        // when
        OrderResponse response = orderService.createOrder(request);

        // then
        assertEquals("CREATED", response.getStatus());
        verify(orderRepository, times(1)).save(any(Order.class));
        verify(restTemplate, times(1))
                .postForObject(eq("http://notification-service:8085/api/notifications/order-created"),
                        any(String.class),
                        eq(String.class));
    }

    @Test
    void createOrder_ShouldReturnRejected_WhenBookUnavailable() {
        // given: book-service ответил, что книга недоступна
        BookAvailabilityResponse br = new BookAvailabilityResponse(false);
        when(restTemplate.getForObject(
                anyString(),
                eq(BookAvailabilityResponse.class),
                anyLong())
        ).thenReturn(br);

        // when
        OrderResponse response = orderService.createOrder(request);

        // then
        assertEquals("REJECTED", response.getStatus());
        verify(orderRepository, never()).save(any(Order.class));
    }

    @Test
    void createOrder_ShouldThrow_WhenMissingRequiredFields() {
        // given: не задан userId
        request.setUserId(null);

        // then
        assertThrows(OrderException.class, () -> orderService.createOrder(request));
        verifyNoInteractions(orderRepository);
    }
}
