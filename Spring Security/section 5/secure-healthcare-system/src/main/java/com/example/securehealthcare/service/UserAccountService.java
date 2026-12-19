package com.example.securehealthcare.service;

import com.example.securehealthcare.entity.AppUser;
import com.example.securehealthcare.repository.AppUserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.regex.Pattern;

@Service
public class UserAccountService {

    private static final Logger audit = LoggerFactory.getLogger("AUDIT");

    // 8-64 characters with a lower case, upper case, digit and special character
    // (BCrypt only uses the first 72 bytes, so a maximum length is applied)
    private static final Pattern STRONG_PASSWORD =
            Pattern.compile("^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[^A-Za-z0-9]).{8,64}$");

    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserAccountService(AppUserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public AppUser createUser(AppUser request, String adminUsername) {
        if (!STRONG_PASSWORD.matcher(request.getPassword()).matches()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Weak password: use 8-64 characters with upper, lower, digit and special character");
        }
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Username already exists");
        }

        // Fields are copied one by one, so a client cannot set id, enabled, lock fields, etc.
        AppUser user = new AppUser();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole(request.getRole());
        user.setEnabled(true);

        AppUser saved = userRepository.save(user);
        audit.info("USER_CREATED newUser={} role={} by={}", saved.getUsername(), saved.getRole(), adminUsername);
        return saved;
    }

    @Transactional
    public void unlockUser(String username, String adminUsername) {
        AppUser user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        user.setFailedAttempts(0);
        user.setLockUntil(null);
        userRepository.save(user);
        audit.info("USER_UNLOCKED user={} by={}", username, adminUsername);
    }
}
