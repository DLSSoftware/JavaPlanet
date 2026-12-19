package com.example.productservice;

import com.example.productservice.entity.Product;
import com.example.productservice.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.math.BigDecimal;

@SpringBootApplication
public class ProductServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProductServiceApplication.class, args);
    }

    // Sample catalogue (product ids 1, 2, 3) inserted only when the table is empty
    @Bean
    CommandLineRunner seed(ProductRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                repository.save(new Product(null, "Wireless Mouse", "Ergonomic 2.4GHz mouse", new BigDecimal("799.00"), "Electronics"));
                repository.save(new Product(null, "Mechanical Keyboard", "Blue-switch keyboard", new BigDecimal("2499.00"), "Electronics"));
                repository.save(new Product(null, "Running Shoes", "Lightweight daily trainers", new BigDecimal("3299.00"), "Fashion"));
            }
        };
    }
}
