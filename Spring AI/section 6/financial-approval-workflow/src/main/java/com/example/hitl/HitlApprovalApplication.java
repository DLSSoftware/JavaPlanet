package com.example.hitl;

import com.example.hitl.entity.Account;
import com.example.hitl.entity.Invoice;
import com.example.hitl.repository.AccountRepository;
import com.example.hitl.repository.InvoiceRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.math.BigDecimal;

@SpringBootApplication
public class HitlApprovalApplication {

    public static void main(String[] args) {
        SpringApplication.run(HitlApprovalApplication.class, args);
    }

    // Loads sample accounts and invoices the first time the application runs
    @Bean
    CommandLineRunner loadSampleData(AccountRepository accounts, InvoiceRepository invoices) {
        return args -> {
            if (accounts.count() == 0) {
                accounts.save(account("Operating Account", "500000.00"));
                accounts.save(account("Payroll Account", "200000.00"));
                accounts.save(account("Reserve Account", "1000000.00"));
            }
            if (invoices.count() == 0) {
                invoices.save(invoice("INV-101", "Acme Supplies", "25000.00"));
                invoices.save(invoice("INV-102", "Globex Logistics", "150000.00"));
                invoices.save(invoice("INV-103", "Initech Services", "8000.00"));
            }
        };
    }

    private Account account(String name, String balance) {
        Account account = new Account();
        account.setName(name);
        account.setBalance(new BigDecimal(balance));
        return account;
    }

    private Invoice invoice(String number, String vendor, String amount) {
        Invoice invoice = new Invoice();
        invoice.setInvoiceNumber(number);
        invoice.setVendorName(vendor);
        invoice.setAmount(new BigDecimal(amount));
        invoice.setStatus("UNPAID");
        return invoice;
    }
}
