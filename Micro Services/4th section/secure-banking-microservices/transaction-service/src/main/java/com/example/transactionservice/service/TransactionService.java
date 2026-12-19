package com.example.transactionservice.service;

import com.example.transactionservice.entity.BankTransaction;
import com.example.transactionservice.repository.BankTransactionRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class TransactionService {

    private final BankTransactionRepository repository;
    private final SecurityProperties securityProperties;
    private final RestClient accountClient;

    public TransactionService(BankTransactionRepository repository,
                              SecurityProperties securityProperties,
                              RestClient.Builder restClientBuilder,
                              @Value("${app.account-service.url}") String accountServiceUrl) {
        this.repository = repository;
        this.securityProperties = securityProperties;
        this.accountClient = restClientBuilder.baseUrl(accountServiceUrl).build();
    }

    public BankTransaction transfer(BankTransaction request) {
        if (request.getFromAccount() == null || request.getFromAccount().isBlank()
                || request.getToAccount() == null || request.getToAccount().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "fromAccount and toAccount are required");
        }
        if (request.getAmount() == null || request.getAmount().signum() <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "amount must be greater than zero");
        }

        BankTransaction transaction = new BankTransaction();
        transaction.setFromAccount(request.getFromAccount());
        transaction.setToAccount(request.getToAccount());
        transaction.setAmount(request.getAmount());
        transaction.setStatus("PENDING");
        transaction = repository.save(transaction);

        try {
            accountClient.post()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/accounts/internal/transfer")
                            .queryParam("from", request.getFromAccount())
                            .queryParam("to", request.getToAccount())
                            .queryParam("amount", request.getAmount())
                            .build())
                    // The shared secret is read from external configuration, never hard-coded
                    .header("X-Internal-Api-Key", securityProperties.getInternalApiKey())
                    .retrieve()
                    .toBodilessEntity();
            transaction.setStatus("SUCCESS");
        } catch (RestClientResponseException e) {
            transaction.setStatus("FAILED");
            transaction.setReason(truncate("account-service responded " + e.getStatusCode().value()
                    + ": " + e.getResponseBodyAsString()));
        } catch (RestClientException e) {
            transaction.setStatus("FAILED");
            transaction.setReason("account-service is not reachable");
        }
        return repository.save(transaction);
    }

    public List<BankTransaction> getAllTransactions() {
        return repository.findAll();
    }

    public List<BankTransaction> getTransactionsForAccount(String accountNumber) {
        return repository.findByFromAccountOrToAccountOrderByCreatedAtDesc(accountNumber, accountNumber);
    }

    private String truncate(String text) {
        return text.length() > 480 ? text.substring(0, 480) : text;
    }
}
