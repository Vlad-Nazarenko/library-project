package com.library.notification.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;


// DTO для уведомления о регистрации пользователя.

@Data
public class RegisterNotificationRequest {
    @NotNull
    private Long userId;

    @NotBlank
    private String phone;
}
