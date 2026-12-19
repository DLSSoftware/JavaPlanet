package com.example.banking;

import com.example.banking.entity.Account;
import com.example.banking.entity.AppUser;
import com.example.banking.repository.AccountRepository;
import com.example.banking.repository.AppUserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;

import java.math.BigDecimal;

@SpringBootApplication
public class OnlineBankingApplication {

    public static void main(String[] args) {
        SpringApplication.run(OnlineBankingApplication.class, args);
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // CSRF is disabled only to keep Postman testing simple (see the CSRF and CORS topic)
                .csrf(csrf -> csrf.disable())
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/clickjacking-test.html").permitAll()
                        .anyRequest().authenticated())
                .httpBasic(Customizer.withDefaults())
                .headers(headers -> headers
                                // XSS: the browser may load scripts, images and frames only from this site
                                .contentSecurityPolicy(csp -> csp.policyDirectives(
                                        "default-src 'self'; script-src 'self'; style-src 'self'; img-src 'self' data:; "
                                                + "object-src 'none'; base-uri 'self'; form-action 'self'; frame-ancestors 'none'"))
                                // Clickjacking: no site (not even this one) may put these pages inside a frame
                                .frameOptions(frame -> frame.deny())
                                // Downgrade attacks: browsers must use HTTPS for one year (sent only over HTTPS)
                                .httpStrictTransportSecurity(hsts -> hsts
                                        .includeSubDomains(true)
                                        .maxAgeInSeconds(31536000))
                                // MIME sniffing: the browser must trust the declared Content-Type
                                .contentTypeOptions(Customizer.withDefaults())
                                // Referrer leakage: do not send the page URL to other sites
                                .referrerPolicy(ref -> ref.policy(ReferrerPolicyHeaderWriter.ReferrerPolicy.NO_REFERRER))
                                // Browser features the bank pages do not need
                                .permissionsPolicy(pp -> pp.policy("camera=(), microphone=(), geolocation=()"))
                        // Cache-Control: no-store is added by default, so banking data is not cached
                );
        return http.build();
    }

    @Bean
    public CommandLineRunner seedData(AppUserRepository users, AccountRepository accounts,
                                      PasswordEncoder encoder) {
        return args -> {
            if (users.count() == 0) {
                users.save(new AppUser("customer1", encoder.encode("cust123"), "CUSTOMER", "Ravi Kumar"));
                users.save(new AppUser("customer2", encoder.encode("cust123"), "CUSTOMER", "Sita Devi"));
            }
            if (accounts.count() == 0) {
                accounts.save(new Account("ACC1001", "customer1", new BigDecimal("50000.00")));
                accounts.save(new Account("ACC1002", "customer2", new BigDecimal("25000.00")));
            }
        };
    }
}