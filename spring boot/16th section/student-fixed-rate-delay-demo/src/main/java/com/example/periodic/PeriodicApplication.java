package com.example.periodic;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class PeriodicApplication {

    public static void main(String[] args) {
        SpringApplication.run(PeriodicApplication.class, args);
    }
}
