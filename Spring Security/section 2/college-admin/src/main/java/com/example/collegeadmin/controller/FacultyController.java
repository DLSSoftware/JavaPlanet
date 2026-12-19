package com.example.collegeadmin.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/faculty")
public class FacultyController {

    @GetMapping("/classes")
    public Map<String, Object> classes(Authentication authentication) {
        return Map.of(
                "module", "Faculty",
                "classes", "CSE-A, CSE-B, ECE-A",
                "requestedBy", authentication.getName());
    }

    // Method-level rule: only FACULTY may enter marks (Admin and Principal are blocked here)
    @PreAuthorize("hasRole('FACULTY')")
    @PostMapping("/marks")
    public Map<String, Object> enterMarks(@RequestBody Map<String, Object> marks, Authentication authentication) {
        return Map.of(
                "message", "Marks recorded",
                "enteredBy", authentication.getName(),
                "marks", marks);
    }
}
