package com.example.googlelogin.controller;

import com.example.googlelogin.entity.LmsUser;
import com.example.googlelogin.service.LmsUserService;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.LinkedHashMap;
import java.util.Map;

@RestController
public class HomeController {

    private final LmsUserService lmsUserService;

    public HomeController(LmsUserService lmsUserService) {
        this.lmsUserService = lmsUserService;
    }

    // Public page - tells the visitor where to sign in
    @GetMapping("/")
    public Map<String, String> home() {
        Map<String, String> response = new LinkedHashMap<>();
        response.put("message", "Online Learning Management System");
        response.put("signIn", "http://localhost:8080/oauth2/authorization/google");
        return response;
    }

    // Google redirects here after a successful login
    @GetMapping("/dashboard")
    public Map<String, Object> dashboard(@AuthenticationPrincipal OidcUser oidcUser) {
        Map<String, Object> response = new LinkedHashMap<>();
        response.put("message", "Welcome, " + oidcUser.getFullName());
        response.put("email", oidcUser.getEmail());
        response.put("picture", oidcUser.getPicture());
        response.put("roles", oidcUser.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(a -> a.startsWith("ROLE_"))
                .toList());
        return response;
    }

    // The profile stored in MySQL for the logged-in user
    @GetMapping("/api/me")
    public LmsUser me(@AuthenticationPrincipal OidcUser oidcUser) {
        return lmsUserService.findByEmail(oidcUser.getEmail());
    }
}
