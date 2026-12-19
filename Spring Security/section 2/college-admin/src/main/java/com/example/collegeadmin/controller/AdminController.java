package com.example.collegeadmin.controller;

import com.example.collegeadmin.entity.CollegeUser;
import com.example.collegeadmin.service.CollegeUserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin")
public class AdminController {

    private final CollegeUserService service;

    public AdminController(CollegeUserService service) {
        this.service = service;
    }

    @GetMapping("/users")
    public List<CollegeUser> getUsers() {
        return service.findAll();
    }

    @PostMapping("/users")
    public ResponseEntity<?> createUser(@Valid @RequestBody CollegeUser user) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(service.register(user));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }
}
