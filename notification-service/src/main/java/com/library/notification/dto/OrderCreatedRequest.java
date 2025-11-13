package com.library.notification.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;


// DTO для уведомления о создании заказа.

@Data
public class OrderCreatedRequest {
    @NotNull
    private Long orderId;

    @NotNull
    private Long userId;

    @NotNull
    private Long bookId;

    private String bookTitle;
}
