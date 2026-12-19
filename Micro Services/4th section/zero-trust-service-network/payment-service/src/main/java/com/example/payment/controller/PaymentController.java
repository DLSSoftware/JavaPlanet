package com.example.payment.controller;

import com.example.payment.entity.Payment;
import com.example.payment.service.PaymentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

// Internal API: reachable only over mutual TLS, and only by allow-listed services
@RestController
@RequestMapping("/internal")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @GetMapping("/whoami")
    public Map<String, String> whoami(@RequestAttribute("clientName") String clientName) {
        return Map.of("service", "payment-service", "authenticatedCaller", clientName);
    }

    @PostMapping("/payments")
    public ResponseEntity<Payment> createPayment(@RequestBody Payment payment,
                                                 @RequestAttribute("clientName") String clientName) {
        return ResponseEntity.status(HttpStatus.CREATED).body(paymentService.createPayment(payment, clientName));
    }

    @GetMapping("/payments/order/{orderId}")
    public List<Payment> getByOrder(@PathVariable Long orderId) {
        return paymentService.getByOrderId(orderId);
    }
}
