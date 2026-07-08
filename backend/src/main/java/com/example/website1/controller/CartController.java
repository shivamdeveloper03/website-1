package com.example.website1.controller;

import com.example.website1.dto.CartDtos;
import com.example.website1.service.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {
    private final CartService cartService;

    @GetMapping
    public CartDtos.CartResponse getCart() {
        return cartService.getCart();
    }

    @PostMapping("/items")
    public CartDtos.CartResponse addItem(@Valid @RequestBody CartDtos.AddCartItemRequest request) {
        return cartService.addItem(request);
    }

    @PutMapping("/items/{cartItemId}")
    public CartDtos.CartResponse updateItem(@PathVariable Long cartItemId,
                                            @Valid @RequestBody CartDtos.UpdateCartItemRequest request) {
        return cartService.updateItem(cartItemId, request);
    }

    @DeleteMapping("/items/{cartItemId}")
    public CartDtos.CartResponse removeItem(@PathVariable Long cartItemId) {
        return cartService.removeItem(cartItemId);
    }
}
