package com.example.bankingassistant.service;

import com.example.bankingassistant.entity.Account;
import com.example.bankingassistant.entity.BankTransaction;
import com.example.bankingassistant.repository.AccountRepository;
import com.example.bankingassistant.repository.BankTransactionRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

/**
 * Plain banking logic. The REST controller calls it directly,
 * and the LLM reaches the same methods through BankingTools.
 */
@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final BankTransactionRepository transactionRepository;

    public AccountService(AccountRepository accountRepository, BankTransactionRepository transactionRepository) {
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
    }

    public Account create(String holderName, BigDecimal openingBalance) {
        if (holderName == null || holderName.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Holder name must not be empty");
        }
        BigDecimal balance = openingBalance == null ? BigDecimal.ZERO : openingBalance;
        if (balance.signum() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Opening balance cannot be negative");
        }
        String accountNumber = "ACC" + (1000 + accountRepository.count() + 1);
        return accountRepository.save(new Account(accountNumber, holderName.trim(), balance));
    }

    public Account get(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber == null ? "" : accountNumber.trim().toUpperCase())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Account not found: " + accountNumber));
    }

    public List<BankTransaction> recentTransactions(String accountNumber, int count) {
        Account account = get(accountNumber);
        int size = Math.max(1, Math.min(count, 20));
        return transactionRepository.findByFromAccountOrToAccountOrderByIdDesc(
                account.getAccountNumber(), account.getAccountNumber(), PageRequest.of(0, size));
    }

    @Transactional
    public BankTransaction transfer(String fromAccount, String toAccount, BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Amount must be greater than zero");
        }
        Account from = get(fromAccount);
        Account to = get(toAccount);
        if (from.getAccountNumber().equals(to.getAccountNumber())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot transfer to the same account");
        }
        if (from.getBalance().compareTo(amount) < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Insufficient balance in " + from.getAccountNumber());
        }
        from.setBalance(from.getBalance().subtract(amount));
        to.setBalance(to.getBalance().add(amount));
        accountRepository.save(from);
        accountRepository.save(to);
        return transactionRepository.save(new BankTransaction(
                from.getAccountNumber(), to.getAccountNumber(), amount, "Transfer"));
    }
}
