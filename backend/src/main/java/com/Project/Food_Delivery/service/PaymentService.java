package com.Project.Food_Delivery.service;

import com.Project.Food_Delivery.dto.PaymentResponse;
import com.Project.Food_Delivery.entity.*;
import com.Project.Food_Delivery.repository.CustomerOrderRepository;
import com.Project.Food_Delivery.repository.PaymentTransactionRepository;
import com.Project.Food_Delivery.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final UserRepository userRepository;
    private final CustomerOrderRepository orderRepository;
    private final PaymentTransactionRepository paymentTransactionRepository;

    @Transactional
    public PaymentResponse confirmPayment(Long orderId, String email) {
        User user = findUser(email);

        CustomerOrder order = orderRepository.findByIdAndUser(orderId, user)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));

        PaymentTransaction payment = paymentTransactionRepository.findByOrder(order)
                .orElseThrow(() -> new IllegalArgumentException("Payment transaction not found"));

        if (payment.getStatus() == PaymentStatus.REFUNDED)
            throw new IllegalArgumentException("Refunded payment cannot be confirmed");

        payment.setStatus(PaymentStatus.SUCCESS);
        payment.setUpdatedAt(LocalDateTime.now());
        paymentTransactionRepository.save(payment);

        order.setPaymentStatus(PaymentStatus.SUCCESS);

        if (order.getStatus() == OrderStatus.PLACED)
            order.setStatus(OrderStatus.CONFIRMED);

        orderRepository.save(order);

        return map(payment);
    }

    @Transactional
    public PaymentResponse failPayment(Long orderId, String reason, String email) {
        User user = findUser(email);

        CustomerOrder order = orderRepository.findByIdAndUser(orderId, user)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));

        PaymentTransaction payment = paymentTransactionRepository.findByOrder(order)
                .orElseThrow(() -> new IllegalArgumentException("Payment transaction not found"));

        payment.setStatus(PaymentStatus.FAILED);
        payment.setFailureReason(reason == null || reason.isBlank()
                ? "Payment failed" : reason.trim());
        payment.setUpdatedAt(LocalDateTime.now());
        paymentTransactionRepository.save(payment);

        order.setPaymentStatus(PaymentStatus.FAILED);
        orderRepository.save(order);

        return map(payment);
    }

    @Transactional(readOnly = true)
    public PaymentResponse getPayment(Long orderId, String email) {
        User user = findUser(email);

        CustomerOrder order = orderRepository.findByIdAndUser(orderId, user)
                .orElseThrow(() -> new IllegalArgumentException("Order not found"));

        PaymentTransaction payment = paymentTransactionRepository.findByOrder(order)
                .orElseThrow(() -> new IllegalArgumentException("Payment transaction not found"));

        return map(payment);
    }

    private User findUser(String email) {
        if (email == null || email.isBlank())
            throw new IllegalArgumentException("User email is required");

        return userRepository.findByEmail(email.toLowerCase())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    private PaymentResponse map(PaymentTransaction payment) {
        return PaymentResponse.builder()
                .transactionId(payment.getId())
                .transactionReference(payment.getTransactionReference())
                .orderNumber(payment.getOrder().getOrderNumber())
                .paymentMethod(payment.getPaymentMethod())
                .status(payment.getStatus())
                .amount(payment.getAmount())
                .provider(payment.getProvider())
                .failureReason(payment.getFailureReason())
                .build();
    }
}