package com.library.order.dto;

import lombok.*;


// Ответ от book-service для простейшей проверки наличия.
// Под этот DTO можно сделать легкий GET в book-service

@Data
public class BookAvailabilityResponse {
    private Long bookId;
    private boolean available;
    private Integer copiesAvailable;
    private String title;

    public BookAvailabilityResponse(boolean available) {
        this.available = available;
    }
}
