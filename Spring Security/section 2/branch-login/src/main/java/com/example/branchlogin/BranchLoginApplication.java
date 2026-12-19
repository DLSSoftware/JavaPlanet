package com.example.branchlogin;

import com.example.branchlogin.service.EmployeeService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class BranchLoginApplication {

    public static void main(String[] args) {
        SpringApplication.run(BranchLoginApplication.class, args);
    }

    // Creates demo branches and employees on first start
    @Bean
    CommandLineRunner seedData(EmployeeService service) {
        return args -> service.createDefaultData();
    }
}
