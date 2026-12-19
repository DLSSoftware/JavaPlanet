package com.example.hitl.controller;

import com.example.hitl.entity.Account;
import com.example.hitl.entity.Invoice;
import com.example.hitl.service.FinanceService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// Read-only views, to check the result of approved actions
@RestController
@RequestMapping("/api/finance")
public class FinanceController {

    private final FinanceService service;

    public FinanceController(FinanceService service) {
        this.service = service;
    }

    @GetMapping("/accounts")
    public List<Account> accounts() {
        return service.accounts();
    }

    @GetMapping("/invoices")
    public List<Invoice> invoices() {
        return service.invoices();
    }
}
