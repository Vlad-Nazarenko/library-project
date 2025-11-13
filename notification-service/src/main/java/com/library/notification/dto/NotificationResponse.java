package com.library.notification.dto;

import lombok.AllArgsConstructor;
import lombok.Data;


// Унифицированный ответ контроллера.

@Data
@AllArgsConstructor
public class NotificationResponse {
    private String status;   // OK / ERROR
    private String message;  // пояснение
}
