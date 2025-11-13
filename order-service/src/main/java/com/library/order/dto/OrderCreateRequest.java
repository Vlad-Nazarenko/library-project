package com.library.order.dto;

import lombok.Data;


// Запрос на создание заказа.
// days — на сколько дней бронируем/выдаём (простая модель).

@Data
public class OrderCreateRequest {
    private Long userId;
    private Long bookId;
    private Integer days; // например, 14
}
