package com.library.auth.config;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;


// Используется SimpleClientHttpRequestFactory — совместимая и стабильная реализация.
@Configuration
public class RestTemplateConfig {

    @Bean
    public RestTemplate restTemplate() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5000); // таймаут установки соединения
        factory.setReadTimeout(5000);    // таймаут ожидания ответа

        return new RestTemplate(factory);
    }
}
