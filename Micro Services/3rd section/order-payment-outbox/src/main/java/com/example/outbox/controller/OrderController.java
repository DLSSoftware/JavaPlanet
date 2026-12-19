package com.example.outbox.controller;

import com.example.outbox.entity.Order;
import com.example.outbox.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<Order> createOrder(@RequestHeader("Idempotency-Key") String idempotencyKey,
                                             @RequestBody Order request) {
        Order order = orderService.createOrder(idempotencyKey, request);
        // 201 for a new order, 200 when the same key was already used
        HttpStatus status = order.isReplayed() ? HttpStatus.OK : HttpStatus.CREATED;
        return ResponseEntity.status(status).body(order);
    }

    @GetMapping("/{id}")
    public Order getOrder(@PathVariable Long id) {
        return orderService.getOrder(id);
    }
}
