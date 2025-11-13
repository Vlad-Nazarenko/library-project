package com.library.auth.service;

import com.library.auth.dto.UserLoginRequest;
import com.library.auth.dto.UserRegisterRequest;
import com.library.auth.dto.RegisterNotificationRequest;
import com.library.auth.exception.AuthException;
import com.library.auth.model.Role;
import com.library.auth.model.User;
import com.library.auth.repository.UserRepository;
import com.library.auth.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    private final BCryptPasswordEncoder passwordEncoder;
    private final RestTemplate restTemplate;
    private final KafkaProducerService kafkaProducerService;

    // Регистрация нового пользователя

    public String register(UserRegisterRequest request) {

        // Проверяем, что пользователя с таким номером ещё нет
        if (userRepository.findByPhone(request.getPhone()).isPresent()) {
            throw new AuthException("User already exists");
        }

        // Создаём нового пользователя
        User user = new User();
        user.setPhone(request.getPhone());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole() == null ? Role.USER : request.getRole());
        userRepository.save(user);

        // --- 1) Отправка уведомления в notification-service через REST
        try {
            RegisterNotificationRequest notifyReq = new RegisterNotificationRequest();
            notifyReq.setUserId(user.getId());
            notifyReq.setPhone(user.getPhone());

            restTemplate.postForEntity(
                    "http://notification-service:8085/api/notifications/register",
                    notifyReq,
                    Void.class
            );
        } catch (Exception ex) {
            System.out.println("Не удалось отправить уведомление о регистрации: " + ex.getMessage());
        }

        // --- 2) Отправка события регистрации в Kafka
        try {
            kafkaProducerService.send("user-registered", user);
            System.out.println("Отправлено событие Kafka: user-registered для " + user.getPhone());
        } catch (Exception ex) {
            System.out.println("Ошибка при отправке в Kafka: " + ex.getMessage());
        }

        // --- 3) Генерация и возврат JWT-токена
        return jwtUtil.generateToken(user.getId().toString(), user.getRole().name());
    }

    // Авторизация пользователя
    public String login(UserLoginRequest request) {
        User user = userRepository.findByPhone(request.getPhone())
                .orElseThrow(() -> new AuthException("User not found"));

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new AuthException("Invalid credentials");
        }

        return jwtUtil.generateToken(user.getId().toString(), user.getRole().name());
    }
}
