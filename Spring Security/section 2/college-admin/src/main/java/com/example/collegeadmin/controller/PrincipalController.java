package com.example.collegeadmin.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/principal")
public class PrincipalController {

    @GetMapping("/reports")
    public Map<String, Object> reports(Authentication authentication) {
        return Map.of(
                "module", "Principal",
                "report", "Admission and result summary",
                "requestedBy", authentication.getName(),
                "roles", authentication.getAuthorities().toString());
    }
}
