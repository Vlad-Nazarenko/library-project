package com.library.book.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.library.book.dto.BookRequest;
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
class BookControllerIT {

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
    void addBook_persists_andCallsAdminAndElasticsearch() throws Exception {
        // Мокаем оба внешних вызова: admin-service и elasticsearch
        MockRestServiceServer server = MockRestServiceServer.createServer(restTemplate);
        server.expect(once(),
                        requestTo("http://admin-service:8084/api/admin/sync-book"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess());

        server.expect(once(),
                        requestTo("http://elasticsearch:9200/books/_doc/1")) // id заранее не знаем, но в тесте допустим 1
                .andExpect(method(HttpMethod.PUT))
                .andRespond(withSuccess());

        BookRequest req = new BookRequest();
        req.setTitle("The Hobbit");
        req.setAuthorName("J.R.R. Tolkien");
        req.setGenreName("Fantasy");

        mockMvc.perform(post("/api/books")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title", is("The Hobbit")))
                .andExpect(jsonPath("$.authorName", is("J.R.R. Tolkien")))
                .andExpect(jsonPath("$.genreName", is("Fantasy")));

        // Проверяем, что вызовы ушли
        server.verify();
    }
}
