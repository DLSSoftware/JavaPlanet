package com.example.secureai;

import com.example.secureai.entity.AppUser;
import com.example.secureai.entity.KnowledgeDocument;
import com.example.secureai.repository.AppUserRepository;
import com.example.secureai.repository.KnowledgeDocumentRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@SpringBootApplication
@EnableMethodSecurity
public class SecureAiAssistantApplication {

    public static void main(String[] args) {
        SpringApplication.run(SecureAiAssistantApplication.class, args);
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/register").permitAll()
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated())
            .httpBasic(Customizer.withDefaults());
        return http.build();
    }

    /** Loads demo users and company knowledge the first time the application starts. */
    @Bean
    public CommandLineRunner seedData(AppUserRepository users,
                                      KnowledgeDocumentRepository documents,
                                      PasswordEncoder encoder) {
        return args -> {
            if (users.count() == 0) {
                users.save(new AppUser("admin", encoder.encode("admin123"), "ADMIN", "HR"));
                users.save(new AppUser("manager1", encoder.encode("manager123"), "MANAGER", "Engineering"));
                users.save(new AppUser("employee1", encoder.encode("emp123"), "EMPLOYEE", "Engineering"));
            }
            if (documents.count() == 0) {
                documents.save(new KnowledgeDocument("Leave Policy",
                    "All employees receive 24 paid leave days per year. Leave requests must be submitted "
                    + "at least 3 days in advance through the HR portal.", "EMPLOYEE"));
                documents.save(new KnowledgeDocument("Work From Home Policy",
                    "Employees may work from home up to 2 days per week with prior approval from their manager.",
                    "EMPLOYEE"));
                documents.save(new KnowledgeDocument("Performance Review Guidelines",
                    "Managers must complete annual performance reviews by 31 March. Ratings use a 1 to 5 scale "
                    + "and need written justification. Salary revision recommendations go to HR by 15 April.",
                    "MANAGER"));
                documents.save(new KnowledgeDocument("Salary Bands",
                    "Confidential. Grade L1 salary band is 6 to 9 lakh INR, L2 is 9 to 15 lakh INR and L3 is "
                    + "15 to 25 lakh INR per year. Only HR administrators may view this document.", "ADMIN"));
                documents.save(new KnowledgeDocument("Security Incident Response Plan",
                    "Confidential. Security incidents must be reported to the security desk within 30 minutes. "
                    + "The administrator on duty isolates the affected system and informs the CTO.", "ADMIN"));
            }
        };
    }
}
