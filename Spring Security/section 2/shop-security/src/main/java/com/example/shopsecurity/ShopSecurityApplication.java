package com.example.shopsecurity;

import com.example.shopsecurity.service.ShopService;
import com.example.shopsecurity.service.ShopUserService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class ShopSecurityApplication {

    public static void main(String[] args) {
        SpringApplication.run(ShopSecurityApplication.class, args);
    }

    // Creates demo users and products on first start
    @Bean
    CommandLineRunner seedData(ShopUserService userService, ShopService shopService) {
        return args -> {
            userService.createDefaultUsers();
            shopService.createDefaultProducts();
        };
    }
}
