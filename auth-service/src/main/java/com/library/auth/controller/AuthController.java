package com.library.auth.controller;

import com.library.auth.dto.*;
import com.library.auth.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;


// REST-контроллер для операций аутентификации.
// Обрабатывает /api/auth/register и /api/auth/login.

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

// Регистрация нового пользователя.

    @PostMapping("/register")
    public AuthResponse register(@RequestBody UserRegisterRequest request) {
        String token = authService.register(request);
        return new AuthResponse(token);
    }

//Авторизация пользователя.
    @PostMapping("/login")
    public AuthResponse login(@RequestBody UserLoginRequest request) {
        String token = authService.login(request);
        return new AuthResponse(token);
    }
}
