package com.example.portalsession.controller;

import com.example.portalsession.entity.Employee;
import com.example.portalsession.service.EmployeeService;
import jakarta.servlet.http.HttpSession;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
public class PortalController {

    private final EmployeeService employeeService;

    public PortalController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    // Self-service page: employee details plus the details of the current session
    @GetMapping("/api/profile")
    public Map<String, Object> profile(Authentication authentication, HttpSession session) {
        Employee employee = employeeService.findByUsername(authentication.getName());

        Map<String, Object> profile = new LinkedHashMap<>();
        profile.put("fullName", employee.getFullName());
        profile.put("username", employee.getUsername());
        profile.put("department", employee.getDepartment());
        profile.put("role", employee.getRole());
        profile.put("leaveBalance", employee.getLeaveBalance());
        profile.put("sessionId", session.getId());
        profile.put("sessionCreated", Instant.ofEpochMilli(session.getCreationTime()).toString());
        profile.put("lastAccessed", Instant.ofEpochMilli(session.getLastAccessedTime()).toString());
        profile.put("timeoutSeconds", session.getMaxInactiveInterval());
        return profile;
    }

    // Idle timeout: the session id sent by the client is no longer valid
    @GetMapping("/session-invalid")
    public ResponseEntity<Map<String, String>> sessionInvalid() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "Session timed out or is invalid. Please login again"));
    }

    // Concurrent login: this session was ended because the same user logged in elsewhere
    // (or an admin or the user ended it)
    @GetMapping("/session-expired")
    public ResponseEntity<Map<String, String>> sessionExpired() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("error", "Session expired because it was ended from another login. Please login again"));
    }
}
