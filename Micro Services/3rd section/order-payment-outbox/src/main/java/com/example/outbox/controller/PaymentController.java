package com.example.outbox.controller;

import com.example.outbox.entity.Payment;
import com.example.outbox.service.PaymentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping
    public ResponseEntity<Payment> pay(@RequestHeader("Idempotency-Key") String idempotencyKey,
                                       @RequestBody Payment request) {
        Payment payment = paymentService.pay(idempotencyKey, request);
        HttpStatus status = payment.isReplayed() ? HttpStatus.OK : HttpStatus.CREATED;
        return ResponseEntity.status(status).body(payment);
    }
}
