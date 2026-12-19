package com.example.orderservice.controller;

import com.example.orderservice.entity.CustomerOrder;
import com.example.orderservice.entity.SagaLog;
import com.example.orderservice.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // POST /api/orders   (starts the saga; check "status" in the response)
    @PostMapping
    public ResponseEntity<CustomerOrder> placeOrder(@RequestBody CustomerOrder order) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.placeOrder(order));
    }

    // GET /api/orders
    @GetMapping
    public List<CustomerOrder> getAllOrders() {
        return orderService.getAllOrders();
    }

    // GET /api/orders/{id}
    @GetMapping("/{id}")
    public ResponseEntity<CustomerOrder> getOrderById(@PathVariable Long id) {
        return orderService.getOrderById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // GET /api/orders/{id}/saga   (every step and compensation of the saga)
    @GetMapping("/{id}/saga")
    public List<SagaLog> getSagaLog(@PathVariable Long id) {
        return orderService.getSagaLog(id);
    }

    // PUT /api/orders/{id}/cancel   (refund payment + release stock)
    @PutMapping("/{id}/cancel")
    public CustomerOrder cancelOrder(@PathVariable Long id) {
        return orderService.cancelOrder(id);
    }

    // POST /api/orders/{id}/retry-compensation   (for orders in COMPENSATION_PENDING)
    @PostMapping("/{id}/retry-compensation")
    public CustomerOrder retryCompensation(@PathVariable Long id) {
        return orderService.retryCompensation(id);
    }
}
