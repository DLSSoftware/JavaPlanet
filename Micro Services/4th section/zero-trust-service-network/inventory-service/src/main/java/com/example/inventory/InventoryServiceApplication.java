package com.example.inventory;

import com.example.inventory.entity.InventoryItem;
import com.example.inventory.repository.InventoryItemRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class InventoryServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(InventoryServiceApplication.class, args);
    }

    // Sample stock
    @Bean
    public CommandLineRunner loadStock(InventoryItemRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                repository.save(new InventoryItem("LAPTOP-001", "Business Laptop", 55000.0, 10));
                repository.save(new InventoryItem("PHONE-001", "Smart Phone", 25000.0, 25));
                repository.save(new InventoryItem("HEADSET-001", "Wireless Headset", 3000.0, 2));
            }
        };
    }
}
