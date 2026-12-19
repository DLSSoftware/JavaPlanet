package com.example.mobilebankingauth.controller;

import com.example.mobilebankingauth.entity.User;
import com.example.mobilebankingauth.service.AccountService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/account")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    // Protected: needs "Authorization: Bearer <token>"
    @GetMapping("/profile")
    public Map<String, Object> profile(Authentication authentication) {
        User user = accountService.getByMobileNumber(authentication.getName());
        return Map.of(
                "fullName", user.getFullName(),
                "mobileNumber", user.getMobileNumber(),
                "email", user.getEmail(),
                "accountNumber", user.getAccountNumber());
    }

    // Protected: needs "Authorization: Bearer <token>"
    @GetMapping("/balance")
    public Map<String, Object> balance(Authentication authentication) {
        User user = accountService.getByMobileNumber(authentication.getName());
        return Map.of(
                "accountNumber", user.getAccountNumber(),
                "balance", user.getBalance());
    }
}
