package com.example.collegeadmin.controller;

import com.example.collegeadmin.entity.CollegeUser;
import com.example.collegeadmin.service.CollegeUserService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/student")
public class StudentController {

    private final CollegeUserService service;

    public StudentController(CollegeUserService service) {
        this.service = service;
    }

    @GetMapping("/profile")
    public CollegeUser profile(Authentication authentication) {
        return service.findByUsername(authentication.getName());
    }
}
