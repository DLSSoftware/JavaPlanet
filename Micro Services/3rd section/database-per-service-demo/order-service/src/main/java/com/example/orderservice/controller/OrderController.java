package com.example.orderservice.controller;

import com.example.orderservice.entity.CustomerOrder;
import com.example.orderservice.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // POST /api/orders
    @PostMapping
    public ResponseEntity<CustomerOrder> placeOrder(@RequestBody CustomerOrder order) {
        return ResponseEntity.status(HttpStatus.CREATED).body(orderService.placeOrder(order));
    }

    // GET /api/orders  (order database only, works even when product-service is down)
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

    // GET /api/orders/customer/{customerName}
    @GetMapping("/customer/{customerName}")
    public List<CustomerOrder> getOrdersByCustomer(@PathVariable String customerName) {
        return orderService.getOrdersByCustomer(customerName);
    }

    // GET /api/orders/{id}/details  (order + current product data, combined by calling the product API)
    @GetMapping("/{id}/details")
    public Map<String, Object> getOrderDetails(@PathVariable Long id) {
        return orderService.getOrderDetails(id);
    }

    // PUT /api/orders/{id}/cancel
    @PutMapping("/{id}/cancel")
    public CustomerOrder cancelOrder(@PathVariable Long id) {
        return orderService.cancelOrder(id);
    }
}
