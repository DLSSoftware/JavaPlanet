package com.example.ssoserver.controller;

import com.example.ssoserver.service.UniversityUserService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
public class SsoController {

    private final UniversityUserService userService;

    public SsoController(UniversityUserService userService) {
        this.userService = userService;
    }

    // Shows who currently holds the SSO session
    @GetMapping("/")
    public Map<String, Object> sessionInfo(Authentication authentication) {
        List<String> authorities = new ArrayList<>();
        for (GrantedAuthority authority : authentication.getAuthorities()) {
            authorities.add(authority.getAuthority());
        }
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("message", "University SSO session is active");
        response.put("username", authentication.getName());
        response.put("authorities", authorities);
        return response;
    }

    // Admin only
    @GetMapping("/api/users")
    public List<Map<String, Object>> users(Authentication authentication) {
        boolean admin = false;
        for (GrantedAuthority authority : authentication.getAuthorities()) {
            if ("ROLE_ADMIN".equals(authority.getAuthority())) {
                admin = true;
            }
        }
        if (!admin) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "admin_only");
        }
        return userService.findAllUsers();
    }
}
