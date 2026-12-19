package com.example.auth;

import com.example.auth.entity.AppUser;
import com.example.auth.repository.AppUserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@SpringBootApplication
public class AuthServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AuthServiceApplication.class, args);
    }

    // Seeds one support AGENT and one CUSTOMER (passwords stored BCrypt-hashed)
    @Bean
    public CommandLineRunner initUsers(AppUserRepository userRepository) {
        return args -> {
            BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
            if (!userRepository.existsByUsername("agent1")) {
                userRepository.save(new AppUser("agent1", encoder.encode("agent123"),
                        "Support Agent One", "agent1@support.com", "AGENT"));
            }
            if (!userRepository.existsByUsername("customer1")) {
                userRepository.save(new AppUser("customer1", encoder.encode("customer123"),
                        "Ravi Kumar", "ravi.kumar@example.com", "CUSTOMER"));
            }
        };
    }
}
