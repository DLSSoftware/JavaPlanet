package com.example.portalservice.controller;

import com.example.portalservice.entity.Grade;
import com.example.portalservice.service.PortalService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/student")
public class StudentController {

    private final PortalService portalService;

    public StudentController(PortalService portalService) {
        this.portalService = portalService;
    }

    // The student's identity comes from the JWT, so a student can only see their own grades
    @GetMapping("/grades")
    public List<Grade> myGrades(Authentication authentication) {
        return portalService.myGrades(authentication.getName());
    }
}
