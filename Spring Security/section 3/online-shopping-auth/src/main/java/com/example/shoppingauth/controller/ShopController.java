package com.example.shoppingauth.controller;

import com.example.shoppingauth.entity.Customer;
import com.example.shoppingauth.service.CustomerService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/shop")
public class ShopController {

    private final CustomerService customerService;

    public ShopController(CustomerService customerService) {
        this.customerService = customerService;
    }

    // Protected: needs "Authorization: Bearer <token>"
    @GetMapping("/profile")
    public Map<String, Object> profile(Authentication authentication) {
        Customer customer = customerService.getByEmail(authentication.getName());
        return Map.of(
                "name", customer.getName(),
                "email", customer.getEmail(),
                "role", customer.getRole());
    }

    // Protected: only authenticated customers can see the product list
    @GetMapping("/products")
    public List<Map<String, Object>> products() {
        return List.of(
                Map.of("id", 1, "name", "Wireless Mouse", "price", 799),
                Map.of("id", 2, "name", "Mechanical Keyboard", "price", 2499),
                Map.of("id", 3, "name", "USB-C Hub", "price", 1499));
    }
}
