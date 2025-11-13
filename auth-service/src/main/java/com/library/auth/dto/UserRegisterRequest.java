package com.library.auth.dto;

import com.library.auth.model.Role;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

// DTO для регистрации нового пользователя.
// Принимается из тела POST-запроса в AuthController.
@AllArgsConstructor
@NoArgsConstructor
@Data
public class UserRegisterRequest {
    private String phone;
    private String password;
    private Role role = Role.USER; // По умолчанию роль USER
}
