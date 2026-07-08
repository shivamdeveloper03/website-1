package com.example.website1.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

public class ProductDtos {
    @Data
    public static class ProductRequest {
        @NotBlank
        private String name;
        private String description;
        @NotNull
        @DecimalMin("0.01")
        private BigDecimal price;
        @NotNull
        @Min(0)
        private Integer stock;
        private String imageUrl;
        private Boolean active = true;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProductResponse {
        private Long id;
        private String name;
        private String description;
        private BigDecimal price;
        private Integer stock;
        private String imageUrl;
        private Boolean active;
    }
}
