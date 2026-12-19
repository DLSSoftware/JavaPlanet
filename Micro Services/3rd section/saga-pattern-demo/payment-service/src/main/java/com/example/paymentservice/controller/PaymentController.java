package com.example.paymentservice.controller;

import com.example.paymentservice.entity.Payment;
import com.example.paymentservice.service.PaymentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    // POST /api/payments   (saga step: take the payment)
    @PostMapping
    public ResponseEntity<Payment> processPayment(@RequestBody Payment payment) {
        return ResponseEntity.status(HttpStatus.CREATED).body(paymentService.processPayment(payment));
    }

    // POST /api/payments/order/{orderId}/refund   (compensation: give the money back)
    @PostMapping("/order/{orderId}/refund")
    public Payment refund(@PathVariable Long orderId) {
        return paymentService.refund(orderId);
    }

    // GET /api/payments
    @GetMapping
    public List<Payment> getAllPayments() {
        return paymentService.getAllPayments();
    }

    // GET /api/payments/order/{orderId}
    @GetMapping("/order/{orderId}")
    public ResponseEntity<Payment> getPaymentByOrderId(@PathVariable Long orderId) {
        return paymentService.getPaymentByOrderId(orderId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // POST /api/payments/failure-mode?enabled=true   (test switch)
    @PostMapping("/failure-mode")
    public Map<String, Object> setFailureMode(@RequestParam boolean enabled) {
        paymentService.setFailureMode(enabled);
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("failureMode", paymentService.isFailureMode());
        return response;
    }
}
