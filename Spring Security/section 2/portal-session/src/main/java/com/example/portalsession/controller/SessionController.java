package com.example.portalsession.controller;

import com.example.portalsession.service.SessionService;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
public class SessionController {

    private final SessionService sessionService;

    public SessionController(SessionService sessionService) {
        this.sessionService = sessionService;
    }

    // My active login sessions
    @GetMapping("/api/sessions/my")
    public List<Map<String, Object>> mySessions(Authentication authentication) {
        return sessionService.getActiveSessions(authentication.getName());
    }

    // Log out from all other devices (the current session stays)
    @PostMapping("/api/sessions/logout-others")
    public Map<String, Object> logoutOthers(Authentication authentication, HttpSession session) {
        int ended = sessionService.expireOtherSessions(authentication.getName(), session.getId());
        return Map.of("message", "Other sessions ended", "count", ended);
    }

    // ADMIN: every active session of every user
    @GetMapping("/api/admin/sessions")
    public List<Map<String, Object>> allSessions() {
        return sessionService.getAllActiveSessions();
    }

    // ADMIN: force a user out
    @PostMapping("/api/admin/sessions/{username}/expire")
    public Map<String, Object> expireUser(@PathVariable String username) {
        int ended = sessionService.expireAllSessions(username);
        return Map.of("message", "Sessions ended for " + username, "count", ended);
    }
}
