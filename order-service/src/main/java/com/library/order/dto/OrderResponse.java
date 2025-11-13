package com.library.order.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class OrderResponse {
    private Long orderId;
    private String status;   // CREATED / REJECTED / RETURNED / EXTENDED
    private String message;  // пояснение
}
