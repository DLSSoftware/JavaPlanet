package com.example.transactionservice.repository;

import com.example.transactionservice.entity.BankTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BankTransactionRepository extends JpaRepository<BankTransaction, Long> {

    List<BankTransaction> findByFromAccountOrToAccountOrderByCreatedAtDesc(String fromAccount, String toAccount);
}
