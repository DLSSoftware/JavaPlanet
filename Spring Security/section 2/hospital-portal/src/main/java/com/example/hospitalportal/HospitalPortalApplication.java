package com.example.hospitalportal;

import com.example.hospitalportal.service.StaffService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class HospitalPortalApplication {

    public static void main(String[] args) {
        SpringApplication.run(HospitalPortalApplication.class, args);
    }

    // Creates two demo staff accounts on first start
    @Bean
    CommandLineRunner seedStaff(StaffService staffService) {
        return args -> staffService.createDefaultStaff();
    }
}
