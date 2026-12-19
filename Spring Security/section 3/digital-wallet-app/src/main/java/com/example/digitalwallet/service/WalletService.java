package com.example.digitalwallet.service;

import com.example.digitalwallet.entity.User;
import com.example.digitalwallet.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;

@Service
public class WalletService {

    private final UserRepository userRepository;

    public WalletService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User getWallet(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Wallet not found"));
    }

    @Transactional
    public User addMoney(String email, BigDecimal amount) {
        User user = getWallet(email);
        user.setWalletBalance(user.getWalletBalance().add(amount));
        return userRepository.save(user);
    }
}
