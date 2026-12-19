package com.example.university.controller;

import com.example.university.entity.UserAccount;
import com.example.university.service.UserAccountService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

// ADMIN only (rule "/api/admin/**" in SecurityConfig)
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final UserAccountService userAccountService;

    public AdminController(UserAccountService userAccountService) {
        this.userAccountService = userAccountService;
    }

    @GetMapping("/users")
    public List<UserAccount> allUsers() {
        return userAccountService.getAll();
    }

    @PostMapping("/users")
    public ResponseEntity<?> createUser(@RequestBody UserAccount user) {
        try {
            UserAccount saved = userAccountService.createByAdmin(user);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }
}
