package com.example.securereg.controller;

import com.example.securereg.entity.AppUser;
import com.example.securereg.service.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Public URLs (no login needed): registration, password verification demo, BCrypt hash demo.
 */
@RestController
@RequestMapping("/api")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    // Registration: the password is hashed with BCrypt before it is saved
    @PostMapping("/auth/register")
    public ResponseEntity<?> register(@RequestBody AppUser user) {
        try {
            AppUser saved = userService.register(user);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    // Verification demo: userService.verifyLogin() uses passwordEncoder.matches()
    @PostMapping("/auth/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> credentials) {
        Optional<Boolean> result = userService.verifyLogin(credentials.get("username"), credentials.get("password"));
        if (result.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid username or password"));
        }
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("message", "Password verified successfully");
        body.put("username", credentials.get("username"));
        body.put("hashUpgraded", result.get());
        return ResponseEntity.ok(body);
    }

    // Hash demo: shows that one password gives a different BCrypt hash every time
    // (public only for this lesson: BCrypt is slow on purpose, so do not expose this in production)
    @PostMapping("/public/hash-demo")
    public ResponseEntity<?> hashDemo(@RequestBody Map<String, String> body) {
        try {
            return ResponseEntity.ok(userService.hashDemo(body.get("password")));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    @GetMapping("/public/info")
    public Map<String, String> info() {
        return Map.of(
                "system", "Secure User Registration System",
                "message", "Public endpoint - no login required");
    }
}
