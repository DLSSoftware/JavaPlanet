package com.example.bank.service;

import com.example.bank.entity.Account;
import com.example.bank.entity.TransferRecord;
import com.example.bank.repository.AccountRepository;
import com.example.bank.repository.TransferRecordRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class TransferService {

    private static final Logger log = LoggerFactory.getLogger(TransferService.class);

    // A CHECKED exception (extends Exception). Spring does NOT roll back on checked exceptions by default.
    public static class TransferFailedException extends Exception {
        public TransferFailedException(String message) {
            super(message);
        }
    }

    private final AccountRepository accountRepository;
    private final TransferRecordRepository transferRecordRepository;

    @Value("${app.bank.transfer-limit}")
    private BigDecimal transferLimit;

    public TransferService(AccountRepository accountRepository, TransferRecordRepository transferRecordRepository) {
        this.accountRepository = accountRepository;
        this.transferRecordRepository = transferRecordRepository;
    }

    // ==================================================================
    // 1. THE CORRECT WAY: debit + credit + history = ONE transaction
    //    rollbackFor = Exception.class -> roll back on runtime AND checked exceptions
    // ==================================================================
    @Transactional(rollbackFor = Exception.class)
    public TransferRecord transfer(String from, String to, BigDecimal amount, String failureMode)
            throws TransferFailedException {
        return doTransfer(from, to, amount, failureMode);
    }

    // ==================================================================
    // 2. NO TRANSACTION: every save() commits by itself.
    //    A failure after the debit leaves the money DEBITED but never CREDITED (money lost).
    // ==================================================================
    public TransferRecord transferWithoutTransaction(String from, String to, BigDecimal amount, String failureMode)
            throws TransferFailedException {
        return doTransfer(from, to, amount, failureMode);
    }

    // ==================================================================
    // 3. DEFAULT ROLLBACK RULES: plain @Transactional.
    //    Rolls back on RuntimeException and Error, but COMMITS when a checked exception is thrown.
    // ==================================================================
    @Transactional
    public TransferRecord transferDefaultRules(String from, String to, BigDecimal amount, String failureMode)
            throws TransferFailedException {
        return doTransfer(from, to, amount, failureMode);
    }

    // ==================================================================
    // 4. MANUAL ROLLBACK: no exception, but the business rule says "undo it".
    //    setRollbackOnly() marks the transaction so it is rolled back instead of committed.
    // ==================================================================
    @Transactional(rollbackFor = Exception.class)
    public Map<String, Object> transferWithLimit(String from, String to, BigDecimal amount, String failureMode)
            throws TransferFailedException {
        TransferRecord record = doTransfer(from, to, amount, failureMode);

        Map<String, Object> result = new LinkedHashMap<>();
        if (amount.compareTo(transferLimit) > 0) {
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            log.warn("Amount {} is above the limit {} -> transaction marked for ROLLBACK", amount, transferLimit);
            result.put("committed", false);
            result.put("reason", "Amount " + amount + " is above the limit " + transferLimit
                    + ". Debit, credit and history were rolled back.");
        } else {
            result.put("committed", true);
            result.put("transfer", record);
        }
        return result;
    }

    // ------------------------------------------------------------------
    // The actual work: validate -> DEBIT -> (simulated failure) -> CREDIT -> history
    // It has no @Transactional itself; it joins whatever transaction the caller started (or none).
    // ------------------------------------------------------------------
    private TransferRecord doTransfer(String from, String to, BigDecimal amount, String failureMode)
            throws TransferFailedException {

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
        if (from.equals(to)) {
            throw new IllegalArgumentException("Source and target account must be different");
        }

        Account source = accountRepository.findByAccountNumber(from)
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + from));
        Account target = accountRepository.findByAccountNumber(to)
                .orElseThrow(() -> new IllegalArgumentException("Account not found: " + to));

        if (source.getBalance().compareTo(amount) < 0) {
            // RuntimeException -> rolls back in every transactional method
            throw new IllegalStateException("Insufficient funds in " + from + ": balance "
                    + source.getBalance() + ", requested " + amount);
        }

        // ----- STEP 1: DEBIT -----
        source.setBalance(source.getBalance().subtract(amount));
        accountRepository.saveAndFlush(source);       // the UPDATE is sent to MySQL right now
        log.info("STEP 1 DEBIT : {} debited by {} (new balance {})", from, amount, source.getBalance());

        // ----- simulated crash between debit and credit -----
        if ("AFTER_DEBIT_RUNTIME".equals(failureMode)) {
            log.error("Simulated RUNTIME failure after debit");
            throw new IllegalStateException("Simulated crash after debit (runtime exception)");
        }
        if ("AFTER_DEBIT_CHECKED".equals(failureMode)) {
            log.error("Simulated CHECKED failure after debit");
            throw new TransferFailedException("Simulated bank-network failure after debit (checked exception)");
        }

        // ----- STEP 2: CREDIT -----
        target.setBalance(target.getBalance().add(amount));
        accountRepository.saveAndFlush(target);
        log.info("STEP 2 CREDIT: {} credited by {} (new balance {})", to, amount, target.getBalance());

        // ----- STEP 3: HISTORY -----
        TransferRecord record = new TransferRecord();
        record.setFromAccount(from);
        record.setToAccount(to);
        record.setAmount(amount);
        record.setCreatedAt(LocalDateTime.now());
        TransferRecord saved = transferRecordRepository.save(record);
        log.info("STEP 3 RECORD: transfer history saved with id={}", saved.getId());
        return saved;
    }

    // ------------------------------------------------------------------
    // Read helpers
    // ------------------------------------------------------------------

    // Balances straight from the database + the total. The total must stay constant after every correct transfer.
    @Transactional(readOnly = true)
    public Map<String, Object> balances() {
        Map<String, Object> result = new LinkedHashMap<>();
        BigDecimal total = BigDecimal.ZERO;
        for (Account a : accountRepository.findAll()) {
            result.put(a.getAccountNumber(), a.getBalance());
            total = total.add(a.getBalance());
        }
        result.put("TOTAL", total);
        return result;
    }

    public List<TransferRecord> history() {
        return transferRecordRepository.findTop20ByOrderByIdDesc();
    }
}
