package com.example.bankingassistant.service;

import com.example.bankingassistant.entity.Account;
import com.example.bankingassistant.entity.BankTransaction;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * The tools the LLM is allowed to call. The @Tool description is what the model reads
 * to decide WHEN to call a method, and @ToolParam tells it WHAT to pass in.
 */
@Component
public class BankingTools {

    private static final Logger log = LoggerFactory.getLogger(BankingTools.class);

    private final AccountService accountService;
    private final ExchangeRateService exchangeRateService;

    public BankingTools(AccountService accountService, ExchangeRateService exchangeRateService) {
        this.accountService = accountService;
        this.exchangeRateService = exchangeRateService;
    }

    @Tool(description = "Get the current balance of a bank account using its account number, for example ACC1001")
    public String getBalance(@ToolParam(description = "Account number such as ACC1001") String accountNumber) {
        log.info("TOOL CALLED: getBalance({})", accountNumber);
        try {
            Account account = accountService.get(accountNumber);
            return account.getHolderName() + " (" + account.getAccountNumber() + ") balance: " + account.getBalance();
        } catch (ResponseStatusException e) {
            return "Failed: " + e.getReason();
        }
    }

    @Tool(description = "Get the most recent transactions of a bank account, newest first")
    public List<String> getRecentTransactions(
            @ToolParam(description = "Account number such as ACC1001") String accountNumber,
            @ToolParam(description = "How many transactions to return, between 1 and 20") int count) {
        log.info("TOOL CALLED: getRecentTransactions({}, {})", accountNumber, count);
        List<String> lines = new ArrayList<>();
        try {
            for (BankTransaction t : accountService.recentTransactions(accountNumber, count)) {
                lines.add(t.getCreatedAt() + " | " + t.getFromAccount() + " -> " + t.getToAccount()
                        + " | " + t.getAmount() + " | " + t.getDescription());
            }
        } catch (ResponseStatusException e) {
            lines.add("Failed: " + e.getReason());
        }
        return lines;
    }

    @Tool(description = "Transfer money between two bank accounts. This moves real money, so call it with "
            + "confirmed=true ONLY when the user has clearly said they confirm this exact transfer. "
            + "Otherwise call it with confirmed=false to get a confirmation request.")
    public String transferMoney(
            @ToolParam(description = "Account number to debit, such as ACC1001") String fromAccount,
            @ToolParam(description = "Account number to credit, such as ACC1002") String toAccount,
            @ToolParam(description = "Amount to transfer, a positive number") BigDecimal amount,
            @ToolParam(description = "true only if the user explicitly confirmed this transfer") boolean confirmed) {
        log.info("TOOL CALLED: transferMoney({}, {}, {}, confirmed={})", fromAccount, toAccount, amount, confirmed);
        if (!confirmed) {
            return "CONFIRMATION REQUIRED: ask the user to confirm the transfer of " + amount
                    + " from " + fromAccount + " to " + toAccount + ". Nothing has been transferred yet.";
        }
        try {
            BankTransaction t = accountService.transfer(fromAccount, toAccount, amount);
            return "Transfer successful. Transaction id " + t.getId() + ": " + t.getAmount()
                    + " from " + t.getFromAccount() + " to " + t.getToAccount();
        } catch (ResponseStatusException e) {
            return "Transfer failed: " + e.getReason();
        }
    }

    @Tool(description = "Convert an amount from one currency to another using the live exchange rate. "
            + "Use ISO currency codes such as USD, INR, EUR")
    public String convertCurrency(
            @ToolParam(description = "Amount to convert") BigDecimal amount,
            @ToolParam(description = "Source currency code, for example USD") String fromCurrency,
            @ToolParam(description = "Target currency code, for example INR") String toCurrency) {
        log.info("TOOL CALLED: convertCurrency({}, {}, {})", amount, fromCurrency, toCurrency);
        return exchangeRateService.convert(amount, fromCurrency, toCurrency);
    }
}
