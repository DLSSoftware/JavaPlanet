package com.example.paymentservice.controller;

import com.example.paymentservice.entity.Payment;
import com.example.paymentservice.service.PaymentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    // POST /api/payments?mode=all      (none | retry | circuitbreaker | timeout | all)
    @PostMapping
    public ResponseEntity<Payment> processPayment(@RequestBody Payment payment,
                                                  @RequestParam(defaultValue = "all") String mode) {
        return ResponseEntity.status(HttpStatus.CREATED).body(paymentService.processPayment(payment, mode));
    }

    // GET /api/payments
    @GetMapping
    public List<Payment> getAllPayments() {
        return paymentService.getAllPayments();
    }

    // GET /api/payments/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Payment> getPaymentById(@PathVariable Long id) {
        return paymentService.getPaymentById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // POST /api/payments/{id}/reprocess   (only for payments in PENDING_RETRY)
    @PostMapping("/{id}/reprocess")
    public Payment reprocessPayment(@PathVariable Long id) {
        return paymentService.reprocessPayment(id);
    }

    // GET /api/payments/resilience/status   (state of the circuit breakers)
    @GetMapping("/resilience/status")
    public Map<String, Object> getResilienceStatus() {
        return paymentService.getResilienceStatus();
    }

    // POST /api/payments/resilience/reset   (close the circuit breakers again)
    @PostMapping("/resilience/reset")
    public Map<String, Object> resetCircuitBreakers() {
        return paymentService.resetCircuitBreakers();
    }
}
