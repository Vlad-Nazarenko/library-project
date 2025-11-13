package com.library.order.controller;

import com.library.order.dto.OrderCreateRequest;
import com.library.order.dto.OrderResponse;
import com.library.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public OrderResponse create(@RequestBody OrderCreateRequest request) {
        return orderService.createOrder(request);
    }
}
