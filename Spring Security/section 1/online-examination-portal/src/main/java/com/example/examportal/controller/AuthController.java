package com.example.examportal.controller;

import com.example.examportal.entity.AppUser;
import com.example.examportal.service.AppUserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class AuthController {

    private final AppUserService appUserService;

    public AuthController(AppUserService appUserService) {
        this.appUserService = appUserService;
    }

    // Public: student self-registration
    @PostMapping("/auth/register")
    public ResponseEntity<?> register(@RequestBody AppUser user) {
        try {
            AppUser saved = appUserService.register(user);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    // Public: no login required
    @GetMapping("/public/info")
    public Map<String, String> info() {
        return Map.of(
                "portal", "Online Examination Portal",
                "message", "Public endpoint - no login required");
    }
}
