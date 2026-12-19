package com.example.ssoserver;

import com.example.ssoserver.service.UniversityUserService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class SsoServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(SsoServerApplication.class, args);
    }

    // Inserts three sample university users when the table is empty
    @Bean
    public CommandLineRunner seedUsers(UniversityUserService userService) {
        return args -> userService.seedSampleUsers();
    }
}
