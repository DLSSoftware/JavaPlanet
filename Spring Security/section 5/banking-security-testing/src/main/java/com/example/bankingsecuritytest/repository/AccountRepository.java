package com.example.bankingsecuritytest.repository;

import com.example.bankingsecuritytest.entity.Account;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository extends JpaRepository<Account, Long> {
}
