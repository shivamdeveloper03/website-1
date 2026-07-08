package com.example.website1.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

public class PaymentDtos {
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RazorpayCreateOrderResponse {
        private Long orderId;
        private String razorpayOrderId;
        private Long amount;
        private String currency;
        private String keyId;
    }

    @Data
    public static class VerifyPaymentRequest {
        @NotBlank
        @JsonProperty("razorpay_order_id")
        private String razorpayOrderId;

        @NotBlank
        @JsonProperty("razorpay_payment_id")
        private String razorpayPaymentId;

        @NotBlank
        @JsonProperty("razorpay_signature")
        private String razorpaySignature;
    }

    @Data
    @AllArgsConstructor
    public static class PaymentVerifyResponse {
        private boolean success;
        private String message;
    }

    @Data
    public static class WebhookEventDto {
        private String event;
        private Object payload;
    }
}
