package com.library.order.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.library.order.dto.OrderCreateRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.RestTemplate;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.client.ExpectedCount.once;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(SpringExtension.class)
@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class OrderControllerIT {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16");

    @DynamicPropertySource
    static void props(DynamicPropertyRegistry r) {
        r.add("spring.datasource.url", postgres::getJdbcUrl);
        r.add("spring.datasource.username", postgres::getUsername);
        r.add("spring.datasource.password", postgres::getPassword);
        r.add("spring.jpa.hibernate.ddl-auto", () -> "update");
    }

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;
    @Autowired RestTemplate restTemplate;

    @Test
    void createOrder_persists_andNotifies() throws Exception {
        // Мокаем book-service (наличие книги) и notification-service (уведомление)
        MockRestServiceServer server = MockRestServiceServer.createServer(restTemplate);
        server.expect(once(),
                        requestTo("http://book-service:8082/api/books/42/availability"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess("{\"bookId\":42,\"available\":true,\"copiesAvailable\":3,\"title\":\"The Hobbit\"}",
                        MediaType.APPLICATION_JSON));
        server.expect(once(),
                        requestTo("http://notification-service:8085/api/notifications/order-created"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess());

        OrderCreateRequest req = new OrderCreateRequest();
        req.setUserId(7L);
        req.setBookId(42L);
        req.setDays(10);

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status", is("CREATED")))
                .andExpect(jsonPath("$.message", is("Заказ создан")));

        server.verify();
    }
}
