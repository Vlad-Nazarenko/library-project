package com.library.book.dto;

import lombok.Data;


// DTO для создания или обновления книги.
// Передаётся в теле POST/PUT запросов.

@Data
public class BookRequest {
    private String title;
    private String authorName;
    private String genreName;
}
