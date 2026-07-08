package com.example.website1.controller;

import com.example.website1.dto.OrderDtos;
import com.example.website1.dto.PaymentDtos;
import com.example.website1.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<PaymentDtos.RazorpayCreateOrderResponse> createOrder(@Valid @RequestBody OrderDtos.CreateOrderRequest request) {
        return ResponseEntity.ok(orderService.createOrder(request));
    }

    @GetMapping
    public List<OrderDtos.OrderResponse> listOrders() {
        return orderService.listOrdersForCurrentUser();
    }

    @GetMapping("/{orderId}")
    public OrderDtos.OrderResponse getOrder(@PathVariable Long orderId) {
        return orderService.getOrderById(orderId);
    }
}
