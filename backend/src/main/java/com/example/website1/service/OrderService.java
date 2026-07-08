package com.example.website1.service;

import com.example.website1.dto.OrderDtos;
import com.example.website1.dto.PaymentDtos;
import com.example.website1.entity.*;
import com.example.website1.enums.OrderStatus;
import com.example.website1.enums.PaymentGateway;
import com.example.website1.enums.PaymentStatus;
import com.example.website1.repository.OrderRepository;
import com.example.website1.repository.PaymentRepository;
import com.example.website1.repository.ProductRepository;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class OrderService {
    private final CurrentUserService currentUserService;
    private final CartService cartService;
    private final OrderRepository orderRepository;
    private final PaymentRepository paymentRepository;
    private final ProductRepository productRepository;
    private final RazorpayService razorpayService;

    public PaymentDtos.RazorpayCreateOrderResponse createOrder(OrderDtos.CreateOrderRequest request) {
        User user = currentUserService.getCurrentUser();
        Cart cart = cartService.getOrCreateCart(user);

        if (cart.getItems().isEmpty()) {
            throw new IllegalArgumentException("Cart is empty");
        }

        BigDecimal total = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();

        for (CartItem cartItem : cart.getItems()) {
            Product lockedProduct = productRepository.findWithLockById(cartItem.getProduct().getId())
                    .orElseThrow(() -> new IllegalArgumentException("Product not found"));
            if (!Boolean.TRUE.equals(lockedProduct.getActive())) {
                throw new IllegalArgumentException("Product is inactive: " + lockedProduct.getName());
            }
            if (lockedProduct.getStock() < cartItem.getQuantity()) {
                throw new IllegalArgumentException("Insufficient stock for product: " + lockedProduct.getName());
            }

            BigDecimal lineTotal = lockedProduct.getPrice().multiply(BigDecimal.valueOf(cartItem.getQuantity()));
            total = total.add(lineTotal);

            orderItems.add(OrderItem.builder()
                    .product(lockedProduct)
                    .quantity(cartItem.getQuantity())
                    .unitPrice(lockedProduct.getPrice())
                    .lineTotal(lineTotal)
                    .build());
        }

        if (request.getExpectedTotal() != null && total.compareTo(request.getExpectedTotal().setScale(2, RoundingMode.HALF_UP)) != 0) {
            throw new IllegalArgumentException("Order total mismatch. Client total was tampered.");
        }

        Order order = Order.builder()
                .user(user)
                .totalAmount(total.setScale(2, RoundingMode.HALF_UP))
                .currency("INR")
                .status(OrderStatus.CREATED)
                .paymentStatus(PaymentStatus.CREATED)
                .shippingAddress(request.getShippingAddress())
                .build();
        order = orderRepository.save(order);

        for (OrderItem item : orderItems) {
            item.setOrder(order);
            order.getItems().add(item);
        }
        order = orderRepository.save(order);

        long amountInPaise = order.getTotalAmount().multiply(BigDecimal.valueOf(100)).longValueExact();
        JsonNode response = razorpayService.createOrder(amountInPaise, "INR", "order_" + order.getId());
        String razorpayOrderId = response.get("id").asText();

        order.setRazorpayOrderId(razorpayOrderId);
        orderRepository.save(order);

        Payment payment = Payment.builder()
                .order(order)
                .gateway(PaymentGateway.RAZORPAY)
                .status(PaymentStatus.CREATED)
                .amount(order.getTotalAmount())
                .currency("INR")
                .gatewayOrderId(razorpayOrderId)
                .build();
        paymentRepository.save(payment);

        return PaymentDtos.RazorpayCreateOrderResponse.builder()
                .orderId(order.getId())
                .razorpayOrderId(razorpayOrderId)
                .amount(amountInPaise)
                .currency("INR")
                .keyId(razorpayService.getKeyId())
                .build();
    }

    public OrderDtos.OrderResponse verifyPayment(PaymentDtos.VerifyPaymentRequest request) {
        if (!razorpayService.verifyPaymentSignature(
                request.getRazorpayOrderId(),
                request.getRazorpayPaymentId(),
                request.getRazorpaySignature())) {
            throw new IllegalArgumentException("Invalid payment signature");
        }

        Order order = orderRepository.findByRazorpayOrderId(request.getRazorpayOrderId())
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));

        if (order.getPaymentStatus() == PaymentStatus.VERIFIED || order.getPaymentStatus() == PaymentStatus.CAPTURED) {
            return toResponse(order);
        }

        applySuccessfulPayment(order, request.getRazorpayPaymentId(), request.getRazorpaySignature(), null);
        cartService.clearCart(order.getUser());
        return toResponse(order);
    }

    public void processWebhookPaymentCaptured(String razorpayOrderId, String razorpayPaymentId, String rawPayload) {
        Order order = orderRepository.findByRazorpayOrderId(razorpayOrderId)
                .orElseThrow(() -> new IllegalArgumentException("Order not found for webhook"));
        if (order.getPaymentStatus() == PaymentStatus.VERIFIED || order.getPaymentStatus() == PaymentStatus.CAPTURED) {
            return;
        }
        applySuccessfulPayment(order, razorpayPaymentId, null, rawPayload);
        cartService.clearCart(order.getUser());
    }

    public List<OrderDtos.OrderResponse> listOrdersForCurrentUser() {
        User user = currentUserService.getCurrentUser();
        return orderRepository.findByUserOrderByCreatedAtDesc(user).stream().map(this::toResponse).toList();
    }

    public OrderDtos.OrderResponse getOrderById(Long id) {
        User user = currentUserService.getCurrentUser();
        Order order = orderRepository.findByIdAndUser(id, user)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));
        return toResponse(order);
    }

    private void applySuccessfulPayment(Order order, String paymentId, String signature, String rawPayload) {
        for (OrderItem item : order.getItems()) {
            Product lockedProduct = productRepository.findWithLockById(item.getProduct().getId())
                    .orElseThrow(() -> new IllegalArgumentException("Product not found"));
            if (lockedProduct.getStock() < item.getQuantity()) {
                throw new IllegalStateException("Stock changed before payment confirmation for " + lockedProduct.getName());
            }
            lockedProduct.setStock(lockedProduct.getStock() - item.getQuantity());
            productRepository.save(lockedProduct);
        }

        order.setStatus(OrderStatus.PAID);
        order.setPaymentStatus(PaymentStatus.VERIFIED);
        order.setRazorpayPaymentId(paymentId);
        if (signature != null) {
            order.setRazorpaySignature(signature);
        }
        orderRepository.save(order);

        Payment payment = paymentRepository.findByGatewayOrderId(order.getRazorpayOrderId())
                .orElse(Payment.builder()
                        .order(order)
                        .gateway(PaymentGateway.RAZORPAY)
                        .amount(order.getTotalAmount())
                        .currency(order.getCurrency())
                        .gatewayOrderId(order.getRazorpayOrderId())
                        .build());
        payment.setStatus(PaymentStatus.VERIFIED);
        payment.setGatewayPaymentId(paymentId);
        if (rawPayload != null) {
            payment.setWebhookPayload(rawPayload);
        }
        paymentRepository.save(payment);
    }

    private OrderDtos.OrderResponse toResponse(Order order) {
        var items = order.getItems().stream().map(item -> OrderDtos.OrderItemResponse.builder()
                .productId(item.getProduct().getId())
                .productName(item.getProduct().getName())
                .quantity(item.getQuantity())
                .unitPrice(item.getUnitPrice())
                .lineTotal(item.getLineTotal())
                .build()).toList();

        return OrderDtos.OrderResponse.builder()
                .id(order.getId())
                .status(order.getStatus().name())
                .paymentStatus(order.getPaymentStatus().name())
                .totalAmount(order.getTotalAmount())
                .currency(order.getCurrency())
                .razorpayOrderId(order.getRazorpayOrderId())
                .shippingAddress(order.getShippingAddress())
                .createdAt(order.getCreatedAt())
                .items(items)
                .build();
    }
}
