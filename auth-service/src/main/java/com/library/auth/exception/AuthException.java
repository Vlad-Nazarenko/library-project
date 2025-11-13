package com.library.auth.exception;


// Кастомное исключение для ошибок аутентификации и регистрации.
// Бросается в AuthService и перехватывается в GlobalExceptionHandler.

public class AuthException extends RuntimeException {
    public AuthException(String message) {
        super(message);
    }
}
