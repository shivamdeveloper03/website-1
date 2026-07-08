package com.example.website1.service;

import com.example.website1.dto.CartDtos;
import com.example.website1.entity.Cart;
import com.example.website1.entity.CartItem;
import com.example.website1.entity.Product;
import com.example.website1.entity.User;
import com.example.website1.repository.CartItemRepository;
import com.example.website1.repository.CartRepository;
import com.example.website1.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;

@Service
@RequiredArgsConstructor
@Transactional
public class CartService {
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final CurrentUserService currentUserService;

    public CartDtos.CartResponse getCart() {
        User user = currentUserService.getCurrentUser();
        Cart cart = getOrCreateCart(user);
        return toResponse(cart);
    }

    public CartDtos.CartResponse addItem(CartDtos.AddCartItemRequest request) {
        User user = currentUserService.getCurrentUser();
        Cart cart = getOrCreateCart(user);
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));
        if (!Boolean.TRUE.equals(product.getActive())) {
            throw new IllegalArgumentException("Product is not active");
        }

        CartItem item = cartItemRepository.findByCartAndProduct(cart, product)
                .orElse(CartItem.builder().cart(cart).product(product).quantity(0).build());
        int newQty = item.getQuantity() + request.getQuantity();
        if (newQty > product.getStock()) {
            throw new IllegalArgumentException("Requested quantity exceeds stock");
        }
        item.setQuantity(newQty);
        if (item.getId() == null) {
            cart.getItems().add(item);
        }
        cartItemRepository.save(item);
        return toResponse(cartRepository.findByUser(user).orElseThrow());
    }

    public CartDtos.CartResponse updateItem(Long cartItemId, CartDtos.UpdateCartItemRequest request) {
        User user = currentUserService.getCurrentUser();
        Cart cart = getOrCreateCart(user);
        CartItem item = cart.getItems().stream().filter(ci -> ci.getId().equals(cartItemId)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Cart item not found"));
        if (request.getQuantity() > item.getProduct().getStock()) {
            throw new IllegalArgumentException("Requested quantity exceeds stock");
        }
        item.setQuantity(request.getQuantity());
        cartItemRepository.save(item);
        return toResponse(cartRepository.findByUser(user).orElseThrow());
    }

    public CartDtos.CartResponse removeItem(Long cartItemId) {
        User user = currentUserService.getCurrentUser();
        Cart cart = getOrCreateCart(user);
        CartItem item = cart.getItems().stream().filter(ci -> ci.getId().equals(cartItemId)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Cart item not found"));
        cart.getItems().remove(item);
        cartItemRepository.delete(item);
        return toResponse(cartRepository.findByUser(user).orElseThrow());
    }

    public void clearCart(User user) {
        Cart cart = cartRepository.findByUser(user).orElseGet(() -> createCartForUser(user));
        cart.getItems().clear();
        cartRepository.save(cart);
    }

    public Cart getOrCreateCart(User user) {
        return cartRepository.findByUser(user).orElseGet(() -> createCartForUser(user));
    }

    private Cart createCartForUser(User user) {
        Cart cart = Cart.builder().user(user).items(new ArrayList<>()).build();
        return cartRepository.save(cart);
    }

    private CartDtos.CartResponse toResponse(Cart cart) {
        var items = cart.getItems().stream().map(item -> {
            BigDecimal lineTotal = item.getProduct().getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
            return CartDtos.CartItemResponse.builder()
                    .id(item.getId())
                    .productId(item.getProduct().getId())
                    .productName(item.getProduct().getName())
                    .price(item.getProduct().getPrice())
                    .quantity(item.getQuantity())
                    .lineTotal(lineTotal)
                    .build();
        }).toList();

        BigDecimal total = items.stream().map(CartDtos.CartItemResponse::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return CartDtos.CartResponse.builder()
                .cartId(cart.getId())
                .items(items)
                .total(total)
                .build();
    }
}
