package com.library.auth.service;

import com.library.auth.dto.UserLoginRequest;
import com.library.auth.dto.UserRegisterRequest;
import com.library.auth.exception.AuthException;
import com.library.auth.model.Role;
import com.library.auth.model.User;
import com.library.auth.repository.UserRepository;
import com.library.auth.util.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.client.RestTemplate;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

// Unit-тест  проверяет бизнес-логику AuthService
@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private JwtUtil jwtUtil;
    @Mock private BCryptPasswordEncoder passwordEncoder;
    @Mock private RestTemplate restTemplate;

    @InjectMocks private AuthService authService;

    private User user;

    @BeforeEach
    void setup() {
        user = new User();
        user.setId(1L);
        user.setPhone("+31123456789");
        user.setPassword("encodedPass");
        user.setRole(Role.USER);
    }

    @Test
    void register_ShouldCreateUserAndReturnToken() {
        // given
        UserRegisterRequest request = new UserRegisterRequest("+31123456789", "rawPass", Role.USER);
        when(userRepository.findByPhone(request.getPhone())).thenReturn(Optional.empty());
        when(passwordEncoder.encode(request.getPassword())).thenReturn("encodedPass");
        when(jwtUtil.generateToken(anyString(), anyString())).thenReturn("mockToken");

        // when
        String token = authService.register(request);

        // then
        assertEquals("mockToken", token);
        verify(userRepository).save(any(User.class));
        verify(jwtUtil).generateToken(anyString(), anyString());
    }

    @Test
    void register_ShouldThrowIfUserAlreadyExists() {
        UserRegisterRequest request = new UserRegisterRequest("+31123456789", "rawPass", Role.USER);
        when(userRepository.findByPhone(request.getPhone())).thenReturn(Optional.of(user));

        assertThrows(AuthException.class, () -> authService.register(request));
    }

    @Test
    void login_ShouldReturnToken_WhenCredentialsValid() {
        UserLoginRequest request = new UserLoginRequest("+31123456789", "raw");
        when(userRepository.findByPhone(request.getPhone())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(request.getPassword(), user.getPassword())).thenReturn(true);
        when(jwtUtil.generateToken(anyString(), anyString())).thenReturn("jwt");

        String token = authService.login(request);

        assertEquals("jwt", token);
        verify(jwtUtil).generateToken(anyString(), anyString());
    }

    @Test
    void login_ShouldThrow_WhenPasswordInvalid() {
        UserLoginRequest request = new UserLoginRequest("+31123456789", "wrong");
        when(userRepository.findByPhone(request.getPhone())).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(anyString(), anyString())).thenReturn(false);

        assertThrows(AuthException.class, () -> authService.login(request));
    }
}
