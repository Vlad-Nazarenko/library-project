package com.library.book.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

//DTO для возврата информации о книге наружу (в контроллер).

@Data
@AllArgsConstructor
public class BookResponse {
    private Long id;
    private String title;
    private String authorName;
    private String genreName;
}
