package com.library.order.dto;

import lombok.Getter;
import lombok.Setter;

// DTO, которое ОТПРАВЛЯЕМ в notification-service на /api/notifications/order-created
@Getter @Setter
public class OrderCreatedNotificationRequest {
    private Long orderId;
    private Long userId;
    private Long bookId;
    // можно null
    private String bookTitle;
}
