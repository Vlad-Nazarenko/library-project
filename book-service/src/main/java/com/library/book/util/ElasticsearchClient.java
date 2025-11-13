package com.library.book.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;


// Упрощённый клиент для взаимодействия с Elasticsearch.
// Позволяет индексировать и искать книги.

@Slf4j
@Component
public class ElasticsearchClient {

    private final RestTemplate restTemplate;

    public ElasticsearchClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }


//Добавление документа (книги) в индекс Elasticsearch.

    public void indexBook(Long id, String title) {
        try {
            String url = "http://elasticsearch:9200/books/_doc/" + id;
            String body = String.format("{\"title\":\"%s\"}", title);
            restTemplate.put(url, body);
            log.info(" Book indexed in Elasticsearch: {}", title);
        } catch (Exception e) {
            log.warn("️ Не удалось проиндексировать книгу: {}", e.getMessage());
        }
    }
}
