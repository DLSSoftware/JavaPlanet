package com.example.accountservice.controller;

import com.example.accountservice.entity.Account;
import com.example.accountservice.service.AccountService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    @PostMapping
    public ResponseEntity<Account> createAccount(@RequestBody Account account) {
        return ResponseEntity.status(HttpStatus.CREATED).body(accountService.createAccount(account));
    }

    @GetMapping
    public List<Account> getAllAccounts() {
        return accountService.getAllAccounts();
    }

    @GetMapping("/{accountNumber}")
    public Account getAccount(@PathVariable String accountNumber) {
        return accountService.getAccount(accountNumber);
    }

    @PostMapping("/{accountNumber}/verify-pin")
    public Map<String, Object> verifyPin(@PathVariable String accountNumber,
                                         @RequestBody Map<String, String> body) {
        boolean valid = accountService.verifyPin(accountNumber, body.get("pin"));
        return Map.of("accountNumber", accountNumber, "valid", valid);
    }

    /** Internal endpoint, called only by transaction-service with the shared secret key. */
    @PostMapping("/internal/transfer")
    public Map<String, String> internalTransfer(
            @RequestHeader(value = "X-Internal-Api-Key", required = false) String apiKey,
            @RequestParam String from,
            @RequestParam String to,
            @RequestParam BigDecimal amount) {
        accountService.verifyInternalKey(apiKey);
        accountService.transfer(from, to, amount);
        return Map.of("status", "TRANSFERRED");
    }
}
