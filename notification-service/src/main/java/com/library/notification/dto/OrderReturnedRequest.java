package com.library.notification.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;


// DTO для уведомления о возврате книги.

@Data
public class OrderReturnedRequest {
    @NotNull
    private Long orderId;

    @NotNull
    private Long userId;

    @NotNull
    private Long bookId;
}
