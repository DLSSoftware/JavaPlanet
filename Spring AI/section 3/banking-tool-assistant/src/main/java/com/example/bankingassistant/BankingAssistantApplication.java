package com.example.bankingassistant;

import com.example.bankingassistant.entity.Account;
import com.example.bankingassistant.entity.BankTransaction;
import com.example.bankingassistant.repository.AccountRepository;
import com.example.bankingassistant.repository.BankTransactionRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.math.BigDecimal;

@SpringBootApplication
public class BankingAssistantApplication {

    public static void main(String[] args) {
        SpringApplication.run(BankingAssistantApplication.class, args);
    }

    // Loads demo accounts and history the first time the app starts
    @Bean
    CommandLineRunner seedData(AccountRepository accounts, BankTransactionRepository transactions) {
        return args -> {
            if (accounts.count() > 0) {
                return;
            }
            accounts.save(new Account("ACC1001", "Ravi", new BigDecimal("50000.00")));
            accounts.save(new Account("ACC1002", "Anil", new BigDecimal("25000.00")));
            accounts.save(new Account("ACC1003", "Priya", new BigDecimal("75000.00")));

            transactions.save(new BankTransaction("ACC1001", "ACC1002", new BigDecimal("2000.00"), "Rent"));
            transactions.save(new BankTransaction("ACC1003", "ACC1001", new BigDecimal("5000.00"), "Salary"));
            transactions.save(new BankTransaction("ACC1001", "ACC1003", new BigDecimal("750.00"), "Groceries"));
        };
    }
}
