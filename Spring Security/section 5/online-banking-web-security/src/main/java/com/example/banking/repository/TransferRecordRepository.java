package com.example.banking.repository;

import com.example.banking.entity.TransferRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransferRecordRepository extends JpaRepository<TransferRecord, Long> {

    List<TransferRecord> findByFromAccountOrToAccountOrderByCreatedAtDesc(String fromAccount, String toAccount);
}
