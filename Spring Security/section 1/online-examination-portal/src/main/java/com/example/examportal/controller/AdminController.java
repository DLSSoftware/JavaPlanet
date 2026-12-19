package com.example.examportal.controller;

import com.example.examportal.entity.AppUser;
import com.example.examportal.service.AppUserService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// Protected: ADMIN only (rule "/api/admin/**" in SecurityConfig)
@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AppUserService appUserService;

    public AdminController(AppUserService appUserService) {
        this.appUserService = appUserService;
    }

    @GetMapping("/users")
    public List<AppUser> allUsers() {
        return appUserService.getAll();
    }
}
