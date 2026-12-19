package com.example.bankportal;

import com.example.bankportal.service.AccountService;
import com.example.bankportal.service.BankUserService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class BankApplication {

    public static void main(String[] args) {
        SpringApplication.run(BankApplication.class, args);
    }

    // Creates demo users and accounts on first start
    @Bean
    CommandLineRunner seedData(BankUserService userService, AccountService accountService) {
        return args -> {
            userService.createDefaultUsers();
            accountService.createDefaultAccounts();
        };
    }
}
