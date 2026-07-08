package com.example.website1.config;

import com.example.website1.entity.Product;
import com.example.website1.entity.User;
import com.example.website1.enums.Role;
import com.example.website1.repository.ProductRepository;
import com.example.website1.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;

@Configuration
@RequiredArgsConstructor
public class DataInitializer {
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    CommandLineRunner seedData() {
        return args -> {
            Product testProduct = productRepository.findByActiveTrue().stream()
                    .filter(p -> "Test Product".equalsIgnoreCase(p.getName()))
                    .findFirst()
                    .orElse(null);

            if (testProduct == null) {
                productRepository.save(Product.builder()
                        .name("Test Product")
                        .description("Razorpay test product")
                        .price(new BigDecimal("1.00"))
                        .stock(100)
                        .active(true)
                        .imageUrl("https://placehold.co/600x400")
                        .build());
            } else {
                testProduct.setPrice(new BigDecimal("1.00"));
                if (testProduct.getStock() < 100) {
                    testProduct.setStock(100);
                }
                testProduct.setActive(true);
                productRepository.save(testProduct);
            }

            if (!userRepository.existsByEmail("admin@website1.local")) {
                userRepository.save(User.builder()
                        .name("Admin")
                        .email("admin@website1.local")
                        .password(passwordEncoder.encode("Admin@123"))
                        .role(Role.ADMIN)
                        .build());
            }
        };
    }
}
