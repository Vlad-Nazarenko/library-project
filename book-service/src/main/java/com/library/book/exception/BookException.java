package com.library.book.exception;


// Кастомное исключение для ошибок, связанных с книгами.

public class BookException extends RuntimeException {
    public BookException(String message) {
        super(message);
    }
}
