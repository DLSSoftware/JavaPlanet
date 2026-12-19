package com.example.productionreadyapp;

import com.example.productionreadyapp.entity.AppUser;
import com.example.productionreadyapp.entity.Invoice;
import com.example.productionreadyapp.repository.AppUserRepository;
import com.example.productionreadyapp.repository.InvoiceRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;

@SpringBootApplication
public class ProductionReadyApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProductionReadyApplication.class, args);
    }

    /** Creates the first users and sample invoices. The password comes from configuration, not from code. */
    @Bean
    CommandLineRunner seedData(AppUserRepository userRepository,
                               InvoiceRepository invoiceRepository,
                               PasswordEncoder encoder,
                               @Value("${app.bootstrap-password}") String bootstrapPassword) {
        return args -> {
            if (userRepository.count() > 0) {
                return;
            }
            userRepository.save(buildUser("admin", "ADMIN", bootstrapPassword, encoder));
            userRepository.save(buildUser("user", "USER", bootstrapPassword, encoder));
            userRepository.save(buildUser("ops", "OPS", bootstrapPassword, encoder));

            invoiceRepository.save(buildInvoice("INV-1001", "Acme Corp", "1200.00", "PAID"));
            invoiceRepository.save(buildInvoice("INV-1002", "Globex Ltd", "845.50", "PENDING"));
        };
    }

    private AppUser buildUser(String username, String role, String rawPassword, PasswordEncoder encoder) {
        AppUser user = new AppUser();
        user.setUsername(username);
        user.setPassword(encoder.encode(rawPassword));
        user.setRole(role);
        user.setEnabled(true);
        return user;
    }

    private Invoice buildInvoice(String number, String customer, String amount, String status) {
        Invoice invoice = new Invoice();
        invoice.setInvoiceNumber(number);
        invoice.setCustomerName(customer);
        invoice.setAmount(new BigDecimal(amount));
        invoice.setStatus(status);
        return invoice;
    }
}
