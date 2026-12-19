package com.example.securehealthcare.controller;

import com.example.securehealthcare.entity.AppUser;
import com.example.securehealthcare.service.UserAccountService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/** URL rule in SecurityConfig: only ADMIN may call /api/admin/**. */
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final UserAccountService userAccountService;

    public AdminController(UserAccountService userAccountService) {
        this.userAccountService = userAccountService;
    }

    @PostMapping("/users")
    public ResponseEntity<AppUser> createUser(@Valid @RequestBody AppUser user, Authentication authentication) {
        AppUser saved = userAccountService.createUser(user, authentication.getName());
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    @PostMapping("/users/{username}/unlock")
    public Map<String, String> unlockUser(@PathVariable String username, Authentication authentication) {
        userAccountService.unlockUser(username, authentication.getName());
        return Map.of("message", "User unlocked");
    }
}
