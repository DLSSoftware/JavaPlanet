package com.example.keycloakiam.controller;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.keycloakiam.entity.ClientApplication;
import com.example.keycloakiam.service.ClientApplicationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/clients")
public class ClientApplicationController {

    private final ClientApplicationService clientApplicationService;

    public ClientApplicationController(ClientApplicationService clientApplicationService) {
        this.clientApplicationService = clientApplicationService;
    }

    // ADMIN only
    @PostMapping
    public ResponseEntity<ClientApplication> register(@Valid @RequestBody ClientApplication app) {
        return ResponseEntity.status(HttpStatus.CREATED).body(clientApplicationService.register(app));
    }

    // ADMIN or MANAGER
    @GetMapping
    public List<ClientApplication> list() {
        return clientApplicationService.findAll();
    }

    // ADMIN only
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> delete(@PathVariable Long id) {
        clientApplicationService.delete(id);
        return ResponseEntity.ok(Map.of("message", "Client deleted"));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> conflict(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error", ex.getMessage()));
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<Map<String, String>> notFound(NoSuchElementException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", ex.getMessage()));
    }
}
