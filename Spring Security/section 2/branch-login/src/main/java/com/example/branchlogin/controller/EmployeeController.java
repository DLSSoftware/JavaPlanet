package com.example.branchlogin.controller;

import com.example.branchlogin.entity.Branch;
import com.example.branchlogin.entity.Employee;
import com.example.branchlogin.service.EmployeeService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class EmployeeController {

    private final EmployeeService service;

    public EmployeeController(EmployeeService service) {
        this.service = service;
    }

    // any logged-in employee
    @GetMapping("/employees/me")
    public Employee me(Authentication authentication) {
        return service.findEmployee(authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException("Employee not found"));
    }

    // MANAGER only: employees of the manager's own branch
    @GetMapping("/employees/branch")
    public List<Employee> branchEmployees(Authentication authentication) {
        Employee manager = service.findEmployee(authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException("Manager not found"));
        return service.findByBranch(manager.getBranchCode());
    }

    // MANAGER only: unlock a locked employee of the same branch
    @PostMapping("/employees/{username}/unlock")
    public Employee unlock(@PathVariable String username, Authentication authentication) {
        return service.unlock(authentication.getName(), username);
    }

    // MANAGER only
    @GetMapping("/branches")
    public List<Branch> branches() {
        return service.findAllBranches();
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> badRequest(IllegalArgumentException ex) {
        return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
    }
}
