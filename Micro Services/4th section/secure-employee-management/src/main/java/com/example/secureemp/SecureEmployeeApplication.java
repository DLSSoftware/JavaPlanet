package com.example.secureemp;

import com.example.secureemp.entity.AppUser;
import com.example.secureemp.repository.AppUserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class SecureEmployeeApplication {

    public static void main(String[] args) {
        SpringApplication.run(SecureEmployeeApplication.class, args);
    }

    // Creates one ADMIN and one USER at startup (passwords are stored BCrypt-hashed)
    @Bean
    public CommandLineRunner initUsers(AppUserRepository userRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            if (!userRepository.existsByUsername("admin")) {
                userRepository.save(new AppUser("admin", passwordEncoder.encode("admin123"), "ADMIN"));
            }
            if (!userRepository.existsByUsername("user")) {
                userRepository.save(new AppUser("user", passwordEncoder.encode("user123"), "USER"));
            }
        };
    }
}
