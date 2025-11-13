package com.library.auth.service;

import lombok.RequiredArgsConstructor;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class KafkaProducerService {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    // Отправка JSON-сообщений в Kafka
    public void send(String topic, Object message) {
        kafkaTemplate.send(topic, message);
    }
}
