package com.library.order.service;

import com.library.order.dto.BookAvailabilityResponse;
import com.library.order.dto.OrderCreateRequest;
import com.library.order.dto.OrderCreatedNotificationRequest;
import com.library.order.dto.OrderResponse;
import com.library.order.exception.OrderException;
import com.library.order.model.Order;
import com.library.order.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final RestTemplate restTemplate;

    public OrderResponse createOrder(OrderCreateRequest req) {
        // 1 Проверяем корректность входных данных
        if (req.getBookId() == null || req.getUserId() == null || req.getDays() == null) {
            throw new OrderException("userId, bookId и days обязательны");
        }

        // 2 Проверка, есть ли у пользователя невозвращённые книги
        var activeOrders = orderRepository.findByUserIdAndReturnedFalse(req.getUserId());
        if (!activeOrders.isEmpty()) {
            throw new OrderException("У пользователя есть невозвращённые книги");
        }

        // 3 Проверка, не выданы ли все экземпляры этой книги
        //    (в будущем можно сверять и с admin-service)
        var bookOrders = orderRepository.findByBookIdAndReturnedFalse(req.getBookId());
        if (!bookOrders.isEmpty()) {
            throw new OrderException("Все экземпляры книги уже выданы");
        }

        // 4 Проверяем наличие книги через book-service
        boolean available = true;
        String bookTitle = null;
        try {
            BookAvailabilityResponse br = restTemplate.getForObject(
                    "http://book-service:8082/api/books/{id}/availability",
                    BookAvailabilityResponse.class,
                    req.getBookId()
            );
            if (br != null) {
                available = br.isAvailable();
                bookTitle = br.getTitle();
            }
        } catch (Exception ignored) {}

        if (!available) {
            return new OrderResponse(null, "REJECTED", "Книга недоступна для выдачи");
        }

        // 5 Сохраняем заказ
        Order order = new Order();
        order.setUserId(req.getUserId());
        order.setBookId(req.getBookId());
        order.setStartDate(LocalDate.now());
        order.setEndDate(LocalDate.now().plusDays(req.getDays()));
        order.setStatus("CREATED");
        orderRepository.save(order);

        // 6 Уведомляем notification-service
        try {
            OrderCreatedNotificationRequest notifyReq = new OrderCreatedNotificationRequest();
            notifyReq.setOrderId(order.getId());
            notifyReq.setUserId(order.getUserId());
            notifyReq.setBookId(order.getBookId());
            notifyReq.setBookTitle(bookTitle);

            restTemplate.postForEntity(
                    "http://notification-service:8085/api/notifications/order-created",
                    notifyReq,
                    Void.class
            );
        } catch (Exception ignored) {}

        // 7 Возвращаем ответ клиенту
        return new OrderResponse(order.getId(), order.getStatus(), "Заказ создан");
    }
}