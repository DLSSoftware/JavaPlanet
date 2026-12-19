package com.example.empauth.controller;

import com.example.empauth.entity.Employee;
import com.example.empauth.service.EmployeeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

// ADMIN only (rule "/api/admin/**" in SecurityConfig)
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final EmployeeService employeeService;

    public AdminController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    // Lists employees with their account-status flags (passwords are never returned)
    @GetMapping("/employees")
    public List<Employee> allEmployees() {
        return employeeService.getAll();
    }

    // Lock, unlock, enable, disable, expire an account without touching the password
    @PatchMapping("/employees/{username}/status")
    public ResponseEntity<Employee> updateStatus(@PathVariable String username,
                                                 @RequestBody Map<String, Boolean> changes) {
        return employeeService.updateStatus(username, changes)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
