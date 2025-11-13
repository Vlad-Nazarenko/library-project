package com.library.book.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


// DTO, которое отправляется в admin-service
// при добавлении или обновлении книги.

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AdminBookUpdateRequest {
    private Long bookId;
    private String title;
    private String authorName;
}
