package com.example.website1.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public class OrderDtos {
    @Data
    public static class CreateOrderRequest {
        @NotBlank
        private String shippingAddress;
        @DecimalMin("0.00")
        private BigDecimal expectedTotal;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderItemResponse {
        private Long productId;
        private String productName;
        private Integer quantity;
        private BigDecimal unitPrice;
        private BigDecimal lineTotal;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OrderResponse {
        private Long id;
        private String status;
        private String paymentStatus;
        private BigDecimal totalAmount;
        private String currency;
        private String razorpayOrderId;
        private String shippingAddress;
        private Instant createdAt;
        private List<OrderItemResponse> items;
    }
}
