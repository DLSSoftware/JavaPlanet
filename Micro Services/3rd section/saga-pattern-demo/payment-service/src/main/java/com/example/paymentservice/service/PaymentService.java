package com.example.paymentservice.service;

import com.example.paymentservice.entity.Payment;
import com.example.paymentservice.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final BigDecimal paymentLimit;

    // Test switch: when true, the payment call fails with 500 (the payment service is "broken")
    private final AtomicBoolean failureMode = new AtomicBoolean(false);

    public PaymentService(PaymentRepository paymentRepository,
                          @Value("${payment.limit}") BigDecimal paymentLimit) {
        this.paymentRepository = paymentRepository;
        this.paymentLimit = paymentLimit;
    }

    // ======================= Saga step: take the payment (local transaction) =======================

    public Payment processPayment(Payment request) {
        if (failureMode.get()) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR,
                    "Payment service failure (simulated)");
        }
        if (request.getOrderId() == null || request.getCustomerName() == null || request.getCustomerName().isBlank()
                || request.getAmount() == null || request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "orderId, customerName and an amount greater than 0 are required");
        }

        // Idempotent: the same order is never charged twice
        Optional<Payment> existing = paymentRepository.findByOrderId(request.getOrderId());
        if (existing.isPresent()) {
            return existing.get();
        }

        Payment payment = new Payment();
        payment.setOrderId(request.getOrderId());
        payment.setCustomerName(request.getCustomerName());
        payment.setAmount(request.getAmount());
        payment.setCreatedAt(LocalDateTime.now());

        if (request.getAmount().compareTo(paymentLimit) > 0) {
            payment.setStatus("DECLINED");
            payment.setReason("Amount " + request.getAmount() + " exceeds the payment limit of " + paymentLimit);
        } else {
            payment.setStatus("SUCCESS");
            payment.setTransactionId("TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        }
        return paymentRepository.save(payment);
    }

    // ======================= Compensating transaction: refund =======================

    public Payment refund(Long orderId) {
        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "No payment found for order " + orderId));

        // Idempotent: only a SUCCESS payment is refunded, anything else is returned unchanged
        if ("SUCCESS".equals(payment.getStatus())) {
            payment.setStatus("REFUNDED");
            payment.setReason("Refunded because the order was cancelled");
            paymentRepository.save(payment);
        }
        return payment;
    }

    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    public Optional<Payment> getPaymentByOrderId(Long orderId) {
        return paymentRepository.findByOrderId(orderId);
    }

    public void setFailureMode(boolean enabled) {
        failureMode.set(enabled);
    }

    public boolean isFailureMode() {
        return failureMode.get();
    }
}
