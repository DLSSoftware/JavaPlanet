package com.example.oauth2demo.controller;

import com.example.oauth2demo.service.AuthorizationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/** Authorization Server endpoints. */
@RestController
public class AuthorizationServerController {

    private final AuthorizationService authorizationService;

    public AuthorizationServerController(AuthorizationService authorizationService) {
        this.authorizationService = authorizationService;
    }

    @PostMapping("/api/users")
    public ResponseEntity<Map<String, Object>> registerUser(@RequestBody Map<String, String> body) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authorizationService.registerUser(body));
    }

    @PostMapping("/api/clients")
    public ResponseEntity<Map<String, Object>> registerClient(@RequestBody Map<String, String> body) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authorizationService.registerClient(body));
    }

    @PostMapping("/oauth/authorize")
    public Map<String, String> authorize(@RequestBody Map<String, String> body) {
        return authorizationService.authorize(body);
    }

    @PostMapping("/oauth/token")
    public Map<String, Object> token(@RequestBody Map<String, String> body) {
        return authorizationService.issueToken(body);
    }
}
