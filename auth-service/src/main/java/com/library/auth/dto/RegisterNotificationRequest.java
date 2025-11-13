package com.library.auth.dto;

import lombok.Getter;
import lombok.Setter;

// DTO, которое ПРИСЫЛАЕМ в notification-service на /api/notifications/register
// Поля и названия совпадают с контрактом notification-service
@Getter @Setter
public class RegisterNotificationRequest {
    private Long userId;   // id только что созданного пользователя
    private String phone;  // телефон для уведомления
}
