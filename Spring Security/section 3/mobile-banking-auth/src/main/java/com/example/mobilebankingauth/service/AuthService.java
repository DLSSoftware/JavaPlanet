package com.example.mobilebankingauth.service;

import com.example.mobilebankingauth.entity.User;
import com.example.mobilebankingauth.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.Map;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public User register(String fullName, String mobileNumber, String email, String password) {
        if (userRepository.existsByMobileNumber(mobileNumber)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Mobile number already registered");
        }

        User user = new User();
        user.setFullName(fullName);
        user.setMobileNumber(mobileNumber);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));   // never store plain passwords
        user.setAccountNumber("MB" + ThreadLocalRandom.current().nextLong(1_000_000_000L, 10_000_000_000L));
        user.setBalance(new BigDecimal("10000.00"));          // demo opening balance
        user.setRole("CUSTOMER");

        return userRepository.save(user);
    }

    public Map<String, Object> login(String mobileNumber, String password) {
        User user = userRepository.findByMobileNumber(mobileNumber)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid mobile number or password"));

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid mobile number or password");
        }

        String token = jwtService.generateToken(user.getMobileNumber(), user.getRole());

        return Map.of(
                "tokenType", "Bearer",
                "accessToken", token,
                "expiresInMs", jwtService.getExpirationMs());
    }
}
