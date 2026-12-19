package com.example.collegeadmin;

import com.example.collegeadmin.service.CollegeUserService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class CollegeAdminApplication {

    public static void main(String[] args) {
        SpringApplication.run(CollegeAdminApplication.class, args);
    }

    // Creates one demo user for every role on first start
    @Bean
    CommandLineRunner seedUsers(CollegeUserService service) {
        return args -> service.createDefaultUsers();
    }
}
