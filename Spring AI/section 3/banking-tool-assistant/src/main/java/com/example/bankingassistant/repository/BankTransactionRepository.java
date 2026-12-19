package com.example.bankingassistant.repository;

import com.example.bankingassistant.entity.BankTransaction;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BankTransactionRepository extends JpaRepository<BankTransaction, Long> {

    // newest first; the Pageable limits how many rows come back
    List<BankTransaction> findByFromAccountOrToAccountOrderByIdDesc(String fromAccount, String toAccount, Pageable pageable);
}
