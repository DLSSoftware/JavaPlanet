package com.example.accountservice.service;

import com.example.accountservice.entity.Account;
import com.example.accountservice.repository.AccountRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.List;

@Service
public class AccountService {

    private final AccountRepository accountRepository;
    private final EncryptionService encryptionService;
    private final SecurityProperties securityProperties;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final SecureRandom secureRandom = new SecureRandom();

    public AccountService(AccountRepository accountRepository,
                          EncryptionService encryptionService,
                          SecurityProperties securityProperties) {
        this.accountRepository = accountRepository;
        this.encryptionService = encryptionService;
        this.securityProperties = securityProperties;
    }

    public Account createAccount(Account request) {
        if (isBlank(request.getHolderName()) || isBlank(request.getNationalId()) || isBlank(request.getPin())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "holderName, nationalId and pin are required");
        }
        if (!request.getPin().matches("\\d{4,6}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "pin must be 4 to 6 digits");
        }
        if (request.getBalance() == null || request.getBalance().signum() < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "balance must be zero or more");
        }

        Account account = new Account();
        account.setAccountNumber(generateAccountNumber());
        account.setHolderName(request.getHolderName());
        account.setNationalIdEncrypted(encryptionService.encrypt(request.getNationalId()));
        account.setPinHash(passwordEncoder.encode(request.getPin()));
        account.setBalance(request.getBalance());

        Account saved = accountRepository.save(account);
        saved.setMaskedNationalId(mask(request.getNationalId()));
        return saved;
    }

    @Transactional(readOnly = true)
    public Account getAccount(String accountNumber) {
        return withMaskedNationalId(findAccount(accountNumber));
    }

    @Transactional(readOnly = true)
    public List<Account> getAllAccounts() {
        List<Account> accounts = accountRepository.findAll();
        accounts.forEach(this::withMaskedNationalId);
        return accounts;
    }

    public boolean verifyPin(String accountNumber, String pin) {
        Account account = findAccount(accountNumber);
        return pin != null && passwordEncoder.matches(pin, account.getPinHash());
    }

    @Transactional
    public void transfer(String from, String to, BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "amount must be greater than zero");
        }
        if (from.equals(to)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "source and destination accounts must differ");
        }
        Account source = findAccount(from);
        Account target = findAccount(to);

        if (source.getBalance().compareTo(amount) < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Insufficient balance");
        }
        source.setBalance(source.getBalance().subtract(amount));
        target.setBalance(target.getBalance().add(amount));
        accountRepository.save(source);
        accountRepository.save(target);
    }

    /** Constant-time comparison so the key cannot be guessed through response timing. */
    public void verifyInternalKey(String providedKey) {
        byte[] expected = securityProperties.getInternalApiKey().getBytes(StandardCharsets.UTF_8);
        byte[] provided = providedKey == null ? new byte[0] : providedKey.getBytes(StandardCharsets.UTF_8);
        if (!MessageDigest.isEqual(expected, provided)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid internal API key");
        }
    }

    private Account findAccount(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Account not found: " + accountNumber));
    }

    private Account withMaskedNationalId(Account account) {
        account.setMaskedNationalId(mask(encryptionService.decrypt(account.getNationalIdEncrypted())));
        return account;
    }

    private String generateAccountNumber() {
        String number;
        do {
            number = String.format("ACC%010d", Math.floorMod(secureRandom.nextLong(), 10_000_000_000L));
        } while (accountRepository.existsByAccountNumber(number));
        return number;
    }

    private String mask(String value) {
        if (value.length() <= 4) {
            return "*".repeat(value.length());
        }
        return "*".repeat(value.length() - 4) + value.substring(value.length() - 4);
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
