package com.library.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

// DTO для ответа контроллера.
//Возвращает токен в JSON, например:
// "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."

@Data
@AllArgsConstructor
public class AuthResponse {
    private String token;
}
