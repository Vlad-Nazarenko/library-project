package com.library.book.controller;

import com.library.book.dto.*;
import com.library.book.service.BookService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// REST-контроллер для управления книгами.

@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;

// Добавление книги.

    @PostMapping
    public BookResponse addBook(@RequestBody BookRequest request) {
        return bookService.addBook(request);
    }

//Получение всех книг.

    @GetMapping
    public List<BookResponse> getAllBooks() {
        return bookService.getAllBooks();
    }
}
