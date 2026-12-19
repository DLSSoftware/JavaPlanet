package com.example.employeeportal.controller;

import com.example.employeeportal.entity.Employee;
import com.example.employeeportal.service.EmployeeService;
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

    private final EmployeeService employeeService;

    public AuthController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    // Public: register a new employee (always gets the EMPLOYEE role)
    @PostMapping("/auth/register")
    public ResponseEntity<?> register(@RequestBody Employee employee) {
        try {
            Employee saved = employeeService.register(employee);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    // Public: no login required
    @GetMapping("/public/info")
    public Map<String, String> info() {
        return Map.of(
                "portal", "Secure Employee Portal",
                "message", "Public endpoint - no login required");
    }
}
