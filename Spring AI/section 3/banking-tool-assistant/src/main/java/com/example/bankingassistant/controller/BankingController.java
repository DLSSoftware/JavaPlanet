package com.example.bankingassistant.controller;

import com.example.bankingassistant.entity.Account;
import com.example.bankingassistant.entity.BankTransaction;
import com.example.bankingassistant.service.AccountService;
import com.example.bankingassistant.service.AssistantService;
import com.example.bankingassistant.service.ExchangeRateService;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class BankingController {

    public record AccountRequest(String holderName, BigDecimal openingBalance) {
    }

    public record TransferRequest(String fromAccount, String toAccount, BigDecimal amount) {
    }

    public record ChatRequest(String message) {
    }

    private final AccountService accountService;
    private final ExchangeRateService exchangeRateService;
    private final AssistantService assistantService;

    public BankingController(AccountService accountService,
                             ExchangeRateService exchangeRateService,
                             AssistantService assistantService) {
        this.accountService = accountService;
        this.exchangeRateService = exchangeRateService;
        this.assistantService = assistantService;
    }

    // ---------- normal REST APIs (same logic the tools use) ----------

    @PostMapping("/accounts")
    public Account createAccount(@RequestBody AccountRequest request) {
        return accountService.create(request.holderName(), request.openingBalance());
    }

    @GetMapping("/accounts/{accountNumber}")
    public Account getAccount(@PathVariable String accountNumber) {
        return accountService.get(accountNumber);
    }

    @GetMapping("/accounts/{accountNumber}/transactions")
    public List<BankTransaction> transactions(@PathVariable String accountNumber,
                                              @RequestParam(defaultValue = "5") int count) {
        return accountService.recentTransactions(accountNumber, count);
    }

    @PostMapping("/transfers")
    public BankTransaction transfer(@RequestBody TransferRequest request) {
        return accountService.transfer(request.fromAccount(), request.toAccount(), request.amount());
    }

    @GetMapping("/exchange")
    public Map<String, String> exchange(@RequestParam BigDecimal amount,
                                        @RequestParam String from,
                                        @RequestParam String to) {
        return Map.of("result", exchangeRateService.convert(amount, from, to));
    }

    // ---------- AI assistant (the LLM decides which tool to call) ----------

    @PostMapping("/assistant/chat")
    public Map<String, String> chat(@RequestBody ChatRequest request) {
        return Map.of("question", String.valueOf(request.message()),
                "answer", assistantService.chat(request.message()));
    }
}
