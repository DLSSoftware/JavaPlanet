package com.example.outbox.service;

import com.example.outbox.entity.Order;
import com.example.outbox.entity.OutboxEvent;
import com.example.outbox.entity.Payment;
import com.example.outbox.repository.OrderRepository;
import com.example.outbox.repository.OutboxEventRepository;
import com.example.outbox.repository.PaymentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final OutboxEventRepository outboxEventRepository;

    public PaymentService(PaymentRepository paymentRepository,
                          OrderRepository orderRepository,
                          OutboxEventRepository outboxEventRepository) {
        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
        this.outboxEventRepository = outboxEventRepository;
    }

    // Payment + order status change + outbox event = ONE transaction.
    // A client retry with the same Idempotency-Key can never charge twice.
    @Transactional
    public Payment pay(String idempotencyKey, Payment request) {

        Optional<Payment> existing = paymentRepository.findByIdempotencyKey(idempotencyKey);
        if (existing.isPresent()) {
            log.info("Duplicate payment request for key '{}' -> returning payment {}", idempotencyKey, existing.get().getId());
            Payment payment = existing.get();
            payment.setReplayed(true);
            return payment;
        }

        Order order = orderRepository.findById(request.getOrderId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found: " + request.getOrderId()));

        if ("PAID".equals(order.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Order " + order.getId() + " is already paid");
        }

        Payment payment = new Payment();
        payment.setOrderId(order.getId());
        payment.setAmount(order.getAmount());
        payment.setMethod(request.getMethod());
        payment.setStatus("SUCCESS");
        payment.setIdempotencyKey(idempotencyKey);
        payment.setCreatedAt(LocalDateTime.now());
        payment = paymentRepository.save(payment);

        order.setStatus("PAID");
        orderRepository.save(order);

        String payload = "{\"paymentId\":" + payment.getId()
                + ",\"orderId\":" + order.getId()
                + ",\"amount\":" + payment.getAmount()
                + ",\"method\":\"" + payment.getMethod() + "\"}";
        outboxEventRepository.save(new OutboxEvent("PAYMENT", payment.getId(), "PaymentCompleted", payload));

        log.info("Payment {} saved, order {} marked PAID, PaymentCompleted outbox event stored", payment.getId(), order.getId());
        return payment;
    }
}
