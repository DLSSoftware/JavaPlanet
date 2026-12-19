package com.example.onetoone;

import com.example.onetoone.entity.Student;
import com.example.onetoone.entity.StudentProfile;
import com.example.onetoone.repository.StudentRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
public class OneToOneApplication {

    public static void main(String[] args) {
        SpringApplication.run(OneToOneApplication.class, args);
    }

    // Adds sample data once. Saving a Student also saves its profile (cascade).
    @Bean
    CommandLineRunner seedData(StudentRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                Student ravi = new Student("Ravi Kumar", "ravi@example.com");
                ravi.setProfile(new StudentProfile("9876543210", "12 MG Road", "Hyderabad"));

                Student sneha = new Student("Sneha Reddy", "sneha@example.com");
                sneha.setProfile(new StudentProfile("9123456780", "45 Fort Street", "Warangal"));

                Student anil = new Student("Anil Verma", "anil@example.com");   // no profile yet

                repository.save(ravi);
                repository.save(sneha);
                repository.save(anil);
            }
        };
    }
}
