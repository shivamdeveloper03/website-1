package com.example.website1.repository;

import com.example.website1.entity.Order;
import com.example.website1.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findTopByOrderOrderByCreatedAtDesc(Order order);

    Optional<Payment> findByGatewayOrderId(String gatewayOrderId);
}
