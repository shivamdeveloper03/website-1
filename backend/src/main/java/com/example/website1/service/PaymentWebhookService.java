package com.example.website1.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PaymentWebhookService {
    private final RazorpayService razorpayService;
    private final OrderService orderService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public void processWebhook(String signature, String rawPayload) {
        if (!razorpayService.verifyWebhookSignature(rawPayload, signature)) {
            throw new IllegalArgumentException("Invalid webhook signature");
        }

        try {
            JsonNode root = objectMapper.readTree(rawPayload);
            String event = root.path("event").asText();
            if ("payment.captured".equals(event)) {
                String razorpayOrderId = root.path("payload").path("payment").path("entity").path("order_id").asText();
                String razorpayPaymentId = root.path("payload").path("payment").path("entity").path("id").asText();
                if (!razorpayOrderId.isBlank() && !razorpayPaymentId.isBlank()) {
                    orderService.processWebhookPaymentCaptured(razorpayOrderId, razorpayPaymentId, rawPayload);
                }
            }
        } catch (Exception e) {
            throw new IllegalStateException("Failed to parse webhook payload", e);
        }
    }
}
