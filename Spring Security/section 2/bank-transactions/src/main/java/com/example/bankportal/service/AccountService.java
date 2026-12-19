package com.example.bankportal.service;

import com.example.bankportal.entity.Account;
import com.example.bankportal.repository.AccountRepository;
import org.springframework.security.access.annotation.Secured;
import org.springframework.security.access.prepost.PostAuthorize;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Security rules are placed on the service methods, so they apply
 * no matter which controller (or other class) calls them.
 */
@Service
public class AccountService {

    private final AccountRepository repository;

    public AccountService(AccountRepository repository) {
        this.repository = repository;
    }

    // Only a MANAGER can open an account
    @PreAuthorize("hasRole('MANAGER')")
    public Account openAccount(Account account) {
        if (repository.existsByAccountNumber(account.getAccountNumber())) {
            throw new IllegalArgumentException("Account already exists: " + account.getAccountNumber());
        }
        return repository.save(account);
    }

    // @Secured: simple role check, no expressions
    @Secured("ROLE_MANAGER")
    public List<Account> getAllAccounts() {
        return repository.findAll();
    }

    // Checked AFTER the method runs: a customer may read only his own account,
    // a TELLER or MANAGER may read any account
    @PostAuthorize("returnObject.holderUsername == authentication.name or hasAnyRole('TELLER','MANAGER')")
    public Account getAccount(String accountNumber) {
        return find(accountNumber);
    }

    @PreAuthorize("hasAnyRole('TELLER','MANAGER')")
    @Transactional
    public Account deposit(String accountNumber, BigDecimal amount) {
        checkAmount(amount);
        Account account = find(accountNumber);
        account.setBalance(account.getBalance().add(amount));
        return repository.save(account);
    }

    @PreAuthorize("hasAnyRole('TELLER','MANAGER')")
    @Transactional
    public Account withdraw(String accountNumber, BigDecimal amount) {
        checkAmount(amount);
        Account account = find(accountNumber);
        if (account.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient balance");
        }
        account.setBalance(account.getBalance().subtract(amount));
        return repository.save(account);
    }

    @PreAuthorize("hasRole('MANAGER')")
    public void closeAccount(String accountNumber) {
        repository.delete(find(accountNumber));
    }

    // No security annotation: used only at start-up to load demo data
    public void createDefaultAccounts() {
        if (!repository.existsByAccountNumber("ACC1001")) {
            repository.save(new Account("ACC1001", "customer1", new BigDecimal("5000.00")));
        }
        if (!repository.existsByAccountNumber("ACC1002")) {
            repository.save(new Account("ACC1002", "customer2", new BigDecimal("3000.00")));
        }
    }

    private Account find(String accountNumber) {
        return repository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new NoSuchElementException("Account not found: " + accountNumber));
    }

    private void checkAmount(BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
    }
}
