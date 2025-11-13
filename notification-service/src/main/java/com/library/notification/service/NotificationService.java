package com.library.notification.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.library.notification.dto.OrderCreatedRequest;
import com.library.notification.dto.OrderReturnedRequest;
import com.library.notification.dto.RegisterNotificationRequest;
import com.library.notification.exception.NotificationException;
import com.library.notification.model.DeliveryStatus;
import com.library.notification.model.NotificationLog;
import com.library.notification.model.NotificationType;
import com.library.notification.repository.NotificationLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationLogRepository logRepository;
    private final ObjectMapper objectMapper = new ObjectMapper(); // для удобной сериализация payload

    //  Регистрация
    public void notifyUserRegistered(RegisterNotificationRequest req) {
        String payload = toJsonSafe(req);
        DeliveryStatus status = DeliveryStatus.SUCCESS;

        try {
            // здесь может быть отправка в Telegram/SMS/email
            log.info("Notify USER_REGISTERED: userId={}, phone={}", req.getUserId(), req.getPhone());
        } catch (Exception ex) {
            status = DeliveryStatus.FAILED;
            log.warn("Failed to notify USER_REGISTERED: {}", ex.getMessage());
            throw new NotificationException("Failed to send registration notification");
        } finally {
            saveLog(NotificationType.USER_REGISTERED, status, payload);
        }
    }

    // Создание заказа
    public void notifyOrderCreated(OrderCreatedRequest req) {
        String payload = toJsonSafe(req);
        DeliveryStatus status = DeliveryStatus.SUCCESS;

        try {
            log.info("Notify ORDER_CREATED: orderId={}, userId={}, bookId={}, title={}",
                    req.getOrderId(), req.getUserId(), req.getBookId(),
                    req.getBookTitle() != null ? req.getBookTitle() : "-");
        } catch (Exception ex) {
            status = DeliveryStatus.FAILED;
            log.warn("Failed to notify ORDER_CREATED: {}", ex.getMessage());
            throw new NotificationException("Failed to send order created notification");
        } finally {
            saveLog(NotificationType.ORDER_CREATED, status, payload);
        }
    }

    public void notifyOrderReturned(OrderReturnedRequest req) {
        String payload = toJsonSafe(req);
        DeliveryStatus status = DeliveryStatus.SUCCESS;

        try {
            log.info("Notify ORDER_RETURNED: orderId={}, userId={}, bookId={}",
                    req.getOrderId(), req.getUserId(), req.getBookId());
        } catch (Exception ex) {
            status = DeliveryStatus.FAILED;
            log.warn("Failed to notify ORDER_RETURNED: {}", ex.getMessage());
            throw new NotificationException("Failed to send order returned notification");
        } finally {
            saveLog(NotificationType.ORDER_RETURNED, status, payload);
        }
    }

    private void saveLog(NotificationType type, DeliveryStatus status, String payload) {
        NotificationLog logEntity = NotificationLog.builder()
                .type(type)
                .status(status)
                .payload(payload)
                .createdAt(OffsetDateTime.now())
                .build();
        logRepository.save(logEntity);
    }

    private String toJsonSafe(Object o) {
        try {
            return objectMapper.writeValueAsString(o);
        } catch (JsonProcessingException e) {
            return String.valueOf(o);
        }
    }
}
