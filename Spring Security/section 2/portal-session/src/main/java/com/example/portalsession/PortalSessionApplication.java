package com.example.portalsession;

import com.example.portalsession.service.EmployeeService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class PortalSessionApplication {

    public static void main(String[] args) {
        SpringApplication.run(PortalSessionApplication.class, args);
    }

    // Creates demo employees on first start
    @Bean
    CommandLineRunner seedEmployees(EmployeeService service) {
        return args -> service.createDefaultEmployees();
    }
}
