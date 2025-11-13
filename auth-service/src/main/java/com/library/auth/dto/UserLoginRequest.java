package com.library.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;


// DTO для входа пользователя.
// Используется в методе /login.
@AllArgsConstructor
@NoArgsConstructor
@Data
public class UserLoginRequest {
    private String phone;
    private String password;
}
