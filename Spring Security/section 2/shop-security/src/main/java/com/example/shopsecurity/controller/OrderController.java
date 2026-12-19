package com.example.shopsecurity.controller;

import com.example.shopsecurity.entity.ShopOrder;
import com.example.shopsecurity.service.ShopService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final ShopService service;

    public OrderController(ShopService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ShopOrder> place(@RequestBody Map<String, Integer> body, Authentication authentication) {
        ShopOrder order = service.placeOrder(authentication.getName(), body.get("productId"), body.get("quantity"));
        return ResponseEntity.status(HttpStatus.CREATED).body(order);
    }

    @GetMapping("/my")
    public List<ShopOrder> myOrders(Authentication authentication) {
        return service.getOrdersOf(authentication.getName());
    }

    @GetMapping
    public List<ShopOrder> allOrders() {
        return service.getAllOrders();
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> badRequest(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<Map<String, String>> notFound(NoSuchElementException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", ex.getMessage()));
    }
}
