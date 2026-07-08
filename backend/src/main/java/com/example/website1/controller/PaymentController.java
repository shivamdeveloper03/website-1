package com.example.website1.controller;

import com.example.website1.dto.OrderDtos;
import com.example.website1.dto.PaymentDtos;
import com.example.website1.service.OrderService;
import com.example.website1.service.PaymentWebhookService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {
    private final OrderService orderService;
    private final PaymentWebhookService paymentWebhookService;

    @PostMapping("/verify")
    public ResponseEntity<OrderDtos.OrderResponse> verify(@Valid @RequestBody PaymentDtos.VerifyPaymentRequest request) {
        return ResponseEntity.ok(orderService.verifyPayment(request));
    }

    @PostMapping("/webhook/razorpay")
    public ResponseEntity<Void> webhook(@RequestHeader("X-Razorpay-Signature") String signature,
                                        @RequestBody String rawPayload) {
        paymentWebhookService.processWebhook(signature, rawPayload);
        return ResponseEntity.ok().build();
    }
}
