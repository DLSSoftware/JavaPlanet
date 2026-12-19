package com.example.ecommerce.payment.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;

import org.springframework.stereotype.Service;

import com.example.ecommerce.payment.entity.Payment;
import com.example.ecommerce.payment.repository.PaymentRepository;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;

    public PaymentService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    // Demo only: a real system would call a payment provider here
    public Payment pay(Payment payment) {
        payment.setStatus("SUCCESS");
        payment.setPaidAt(LocalDateTime.now());
        return paymentRepository.save(payment);
    }

    public List<Payment> findAll() {
        return paymentRepository.findAll();
    }

    public Payment findByOrderId(Long orderId) {
        return paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new NoSuchElementException("No payment for order " + orderId));
    }
}
