package com.example.securereg.service;

import com.example.securereg.entity.AppUser;
import com.example.securereg.repository.AppUserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Creates two sample users on first start:
 *  - demo   : hashed with the current cost factor (from application.properties)
 *  - legacy : hashed with the old, weak cost factor 4, to demonstrate automatic hash upgrade
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(AppUserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }
        userRepository.save(user("Demo User", "demo", "demo@example.com",
                passwordEncoder.encode("Demo@1234")));
        userRepository.save(user("Legacy User", "legacy", "legacy@example.com",
                new BCryptPasswordEncoder(4).encode("Legacy@123")));
    }

    private AppUser user(String fullName, String username, String email, String passwordHash) {
        AppUser user = new AppUser();
        user.setFullName(fullName);
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(passwordHash);
        return user;
    }
}
