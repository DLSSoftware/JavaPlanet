package com.example.bank.controller;

import com.example.bank.entity.Account;
import com.example.bank.service.AccountService;
import com.example.bank.service.TransferService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/accounts")
public class AccountController {

    private final AccountService accountService;
    private final TransferService transferService;

    public AccountController(AccountService accountService, TransferService transferService) {
        this.accountService = accountService;
        this.transferService = transferService;
    }

    @PostMapping
    public ResponseEntity<?> create(@RequestBody Account account) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(accountService.create(account));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    @GetMapping
    public List<Account> getAll() {
        return accountService.getAll();
    }

    // All balances and their TOTAL - the quickest way to check if money was lost
    @GetMapping("/balances")
    public Map<String, Object> balances() {
        return transferService.balances();
    }

    @GetMapping("/{accountNumber}")
    public ResponseEntity<?> getByNumber(@PathVariable String accountNumber) {
        try {
            return ResponseEntity.ok(accountService.getByNumber(accountNumber));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", ex.getMessage()));
        }
    }
}
