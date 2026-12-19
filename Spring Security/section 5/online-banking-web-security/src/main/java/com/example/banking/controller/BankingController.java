package com.example.banking.controller;

import com.example.banking.entity.Account;
import com.example.banking.entity.TransferRecord;
import com.example.banking.service.BankingService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class BankingController {

    private static final MediaType HTML_UTF8 = new MediaType("text", "html", StandardCharsets.UTF_8);

    private final BankingService bankingService;

    public BankingController(BankingService bankingService) {
        this.bankingService = bankingService;
    }

    // Open this with "Headers" visible (Postman response Headers tab) to inspect the security headers
    @GetMapping("/security-check")
    public Map<String, String> securityCheck(Authentication authentication) {
        return Map.of("user", authentication.getName(),
                "message", "Check the response headers: Content-Security-Policy, X-Frame-Options, "
                        + "X-Content-Type-Options, Referrer-Policy, Permissions-Policy, Cache-Control");
    }

    @GetMapping("/accounts/me")
    public Account myAccount(Authentication authentication) {
        return bankingService.getMyAccount(authentication.getName());
    }

    @PostMapping("/transfers")
    public ResponseEntity<TransferRecord> transfer(@RequestBody TransferRecord request,
                                                   Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(bankingService.transfer(authentication.getName(), request));
    }

    @GetMapping("/transfers")
    public List<TransferRecord> myTransfers(Authentication authentication) {
        return bankingService.getMyTransfers(authentication.getName());
    }

    @GetMapping("/pages/statement")
    public ResponseEntity<String> statementPage(Authentication authentication) {
        return ResponseEntity.ok().contentType(HTML_UTF8)
                .body(bankingService.buildStatementHtml(authentication.getName()));
    }

    @GetMapping("/pages/search")
    public ResponseEntity<String> searchPage(@RequestParam(defaultValue = "") String keyword) {
        return ResponseEntity.ok().contentType(HTML_UTF8)
                .body(bankingService.buildSearchHtml(keyword));
    }
}
