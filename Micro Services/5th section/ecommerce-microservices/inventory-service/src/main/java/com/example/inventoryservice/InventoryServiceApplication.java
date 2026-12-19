package com.example.inventoryservice;

import com.example.inventoryservice.entity.Inventory;
import com.example.inventoryservice.repository.InventoryRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class InventoryServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(InventoryServiceApplication.class, args);
    }

    // Stock for the three sample products (ids 1, 2, 3)
    @Bean
    CommandLineRunner seed(InventoryRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                repository.save(new Inventory(null, 1L, 50));
                repository.save(new Inventory(null, 2L, 30));
                repository.save(new Inventory(null, 3L, 20));
            }
        };
    }
}
