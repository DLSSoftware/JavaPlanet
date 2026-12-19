package com.example.paymentservice.service;

import com.example.paymentservice.entity.Payment;
import com.example.paymentservice.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private static final BigDecimal GATEWAY_LIMIT = new BigDecimal("100000");

    private final PaymentRepository repository;

    // Simulated payment gateway: amounts above the limit are declined
    public Payment process(Payment payment) {
        payment.setId(null);
        payment.setStatus(payment.getAmount().compareTo(GATEWAY_LIMIT) > 0 ? "FAILED" : "SUCCESS");
        payment.setCreatedAt(LocalDateTime.now());
        return repository.save(payment);
    }

    public Payment getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment not found: " + id));
    }

    public List<Payment> getByUser(Long userId) {
        return repository.findByUserId(userId);
    }
}
