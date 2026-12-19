package com.example.authservice.service;

import com.example.authservice.entity.AppUser;
import com.example.authservice.repository.AppUserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;
import java.util.Set;

@Service
public class AuthService {

    private static final Set<String> ROLES = Set.of("ADMIN", "FACULTY", "STUDENT");

    private final AppUserRepository userRepository;
    private final JwtService jwtService;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public AuthService(AppUserRepository userRepository, JwtService jwtService) {
        this.userRepository = userRepository;
        this.jwtService = jwtService;
    }

    public Map<String, String> register(Map<String, String> request) {
        String username = request.get("username");
        String password = request.get("password");
        String role = request.get("role") == null ? "" : request.get("role").toUpperCase();

        if (username == null || password == null || !ROLES.contains(role)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "username, password and role (ADMIN/FACULTY/STUDENT) are required");
        }
        if (userRepository.findByUsername(username).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username already exists");
        }
        userRepository.save(new AppUser(username, encoder.encode(password), role));
        return Map.of("message", "User registered", "username", username, "role", role);
    }

    public Map<String, String> login(Map<String, String> request) {
        AppUser user = userRepository.findByUsername(request.get("username"))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));

        if (!encoder.matches(request.get("password"), user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials");
        }
        String token = jwtService.generateToken(user.getUsername(), user.getRole());
        return Map.of("token", token, "username", user.getUsername(), "role", user.getRole());
    }
}
