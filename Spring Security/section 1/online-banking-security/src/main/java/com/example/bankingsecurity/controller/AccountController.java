package com.example.bankingsecurity.controller;

import com.example.bankingsecurity.entity.Customer;
import com.example.bankingsecurity.service.CustomerService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

// Protected: only a logged-in CUSTOMER can reach these URLs
@RestController
@RequestMapping("/api/account")
public class AccountController {

    private final CustomerService customerService;

    public AccountController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping("/profile")
    public Customer profile(Authentication authentication) {
        return customerService.getByUsername(authentication.getName());
    }

    @GetMapping("/balance")
    public Map<String, Object> balance(Authentication authentication) {
        Customer customer = customerService.getByUsername(authentication.getName());
        return Map.of(
                "accountNumber", customer.getAccountNumber(),
                "balance", customer.getBalance());
    }
}
