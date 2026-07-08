package com.example.website1.repository;

import com.example.website1.entity.Cart;
import com.example.website1.entity.CartItem;
import com.example.website1.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    Optional<CartItem> findByCartAndProduct(Cart cart, Product product);
}
