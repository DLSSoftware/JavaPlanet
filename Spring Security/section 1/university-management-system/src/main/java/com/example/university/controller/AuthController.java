package com.example.university.controller;

import com.example.university.entity.UserAccount;
import com.example.university.service.UserAccountService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class AuthController {

    private final UserAccountService userAccountService;

    public AuthController(UserAccountService userAccountService) {
        this.userAccountService = userAccountService;
    }

    // Public: student self-registration
    @PostMapping("/auth/register")
    public ResponseEntity<?> register(@RequestBody UserAccount user) {
        try {
            UserAccount saved = userAccountService.register(user);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    // Public: no login required
    @GetMapping("/public/info")
    public Map<String, String> info() {
        return Map.of(
                "system", "University Management System",
                "message", "Public endpoint - no login required");
    }

    // Any logged-in user: the result of AUTHENTICATION (who) and the roles used for AUTHORIZATION (what)
    @GetMapping("/auth/me")
    public Map<String, Object> me(Authentication authentication) {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("username", authentication.getName());
        result.put("authenticated", authentication.isAuthenticated());
        result.put("roles", authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority).toList());
        return result;
    }
}
