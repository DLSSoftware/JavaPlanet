package com.example.secureai.controller;

import com.example.secureai.entity.AppUser;
import com.example.secureai.entity.ChatHistory;
import com.example.secureai.service.AppUserService;
import com.example.secureai.service.AssistantService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AppUserService userService;
    private final AssistantService assistantService;

    public AdminController(AppUserService userService, AssistantService assistantService) {
        this.userService = userService;
        this.assistantService = assistantService;
    }

    @GetMapping("/users")
    public List<AppUser> users() {
        return userService.findAll();
    }

    @PostMapping("/users")
    public ResponseEntity<AppUser> createUser(@RequestBody AppUser request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.createWithRole(request));
    }

    @GetMapping("/history")
    public List<ChatHistory> auditHistory() {
        return assistantService.allHistory();
    }
}
