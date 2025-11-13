package com.library.notification.controller;

import com.library.notification.dto.*;
import com.library.notification.service.NotificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

 // Уведомление о регистрации пользователя.
 // POST /api/notifications/register

    @PostMapping("/register")
    public NotificationResponse userRegistered(@Valid @RequestBody RegisterNotificationRequest request) {
        notificationService.notifyUserRegistered(request);
        return new NotificationResponse("OK", "Registration notification processed");
    }

// Уведомление: заказ создан.
// POST /api/notifications/order-created

    @PostMapping("/order-created")
    public NotificationResponse orderCreated(@Valid @RequestBody OrderCreatedRequest request) {
        notificationService.notifyOrderCreated(request);
        return new NotificationResponse("OK", "Order created notification processed");
    }

// Уведомление: книга возвращена.
// POST /api/notifications/order-returned

    @PostMapping("/order-returned")
    public NotificationResponse orderReturned(@Valid @RequestBody OrderReturnedRequest request) {
        notificationService.notifyOrderReturned(request);
        return new NotificationResponse("OK", "Order returned notification processed");
    }
}
