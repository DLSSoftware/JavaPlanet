package com.example.banking.service;

import com.example.banking.entity.Account;
import com.example.banking.entity.TransferRecord;
import com.example.banking.repository.AccountRepository;
import com.example.banking.repository.TransferRecordRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.HtmlUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class BankingService {

    private static final int MAX_REMARK_LENGTH = 200;

    private final AccountRepository accountRepository;
    private final TransferRecordRepository transferRepository;

    public BankingService(AccountRepository accountRepository, TransferRecordRepository transferRepository) {
        this.accountRepository = accountRepository;
        this.transferRepository = transferRepository;
    }

    public Account getMyAccount(String username) {
        return accountRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No account for user " + username));
    }

    @Transactional
    public TransferRecord transfer(String username, TransferRecord request) {
        Account from = getMyAccount(username);

        if (request.getToAccount() == null || request.getToAccount().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "toAccount is required");
        }
        if (request.getAmount() == null || request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "amount must be greater than zero");
        }
        if (request.getToAccount().equals(from.getAccountNumber())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot transfer to the same account");
        }
        Account to = accountRepository.findByAccountNumber(request.getToAccount())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Receiver account not found"));
        if (from.getBalance().compareTo(request.getAmount()) < 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Insufficient balance");
        }

        from.setBalance(from.getBalance().subtract(request.getAmount()));
        to.setBalance(to.getBalance().add(request.getAmount()));
        accountRepository.save(from);
        accountRepository.save(to);

        TransferRecord record = new TransferRecord();
        record.setFromAccount(from.getAccountNumber());
        record.setToAccount(to.getAccountNumber());
        record.setAmount(request.getAmount());
        record.setRemark(sanitize(request.getRemark()));
        record.setCreatedAt(LocalDateTime.now());
        return transferRepository.save(record);
    }

    public List<TransferRecord> getMyTransfers(String username) {
        Account account = getMyAccount(username);
        return transferRepository.findByFromAccountOrToAccountOrderByCreatedAtDesc(
                account.getAccountNumber(), account.getAccountNumber());
    }

    // HTML page built from stored data (remarks were sanitized when saved)
    public String buildStatementHtml(String username) {
        Account account = getMyAccount(username);
        List<TransferRecord> records = getMyTransfers(username);

        StringBuilder html = new StringBuilder();
        html.append("<!DOCTYPE html><html><head><meta charset=\"UTF-8\"><title>Account Statement</title></head><body>");
        html.append("<h2>Account Statement</h2>");
        html.append("<p>Account: ").append(HtmlUtils.htmlEscape(account.getAccountNumber()))
            .append(" | Balance: ").append(account.getBalance()).append("</p>");
        html.append("<table border=\"1\" cellpadding=\"6\"><tr><th>From</th><th>To</th><th>Amount</th><th>Remark</th></tr>");
        for (TransferRecord r : records) {
            html.append("<tr><td>").append(HtmlUtils.htmlEscape(r.getFromAccount()))
                .append("</td><td>").append(HtmlUtils.htmlEscape(r.getToAccount()))
                .append("</td><td>").append(r.getAmount())
                .append("</td><td>").append(r.getRemark() == null ? "" : r.getRemark())
                .append("</td></tr>");
        }
        html.append("</table></body></html>");
        return html.toString();
    }

    // Reflected input is HTML-encoded before it is written back to the page
    public String buildSearchHtml(String keyword) {
        String safeKeyword = HtmlUtils.htmlEscape(keyword == null ? "" : keyword);
        return "<!DOCTYPE html><html><head><meta charset=\"UTF-8\"><title>Search</title></head><body>"
                + "<h2>Search results</h2><p>You searched for: " + safeKeyword + "</p>"
                + "<p>No matching transactions found.</p></body></html>";
    }

    // Input sanitization: limit length and encode HTML special characters (< > & " ')
    private String sanitize(String text) {
        if (text == null) {
            return "";
        }
        String trimmed = text.trim();
        if (trimmed.length() > MAX_REMARK_LENGTH) {
            trimmed = trimmed.substring(0, MAX_REMARK_LENGTH);
        }
        return HtmlUtils.htmlEscape(trimmed);
    }
}
