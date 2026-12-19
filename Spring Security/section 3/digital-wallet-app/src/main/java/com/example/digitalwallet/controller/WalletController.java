package com.example.digitalwallet.controller;

import com.example.digitalwallet.entity.User;
import com.example.digitalwallet.service.WalletService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.Map;

@RestController
@RequestMapping("/api/wallet")
public class WalletController {

    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    public record AddMoneyRequest(@NotNull @Positive BigDecimal amount) {
    }

    // Protected: needs a valid ACCESS token
    @GetMapping("/balance")
    public Map<String, Object> balance(Authentication authentication) {
        User user = walletService.getWallet(authentication.getName());
        return Map.of(
                "name", user.getName(),
                "email", user.getEmail(),
                "balance", user.getWalletBalance());
    }

    // Protected: needs a valid ACCESS token
    @PostMapping("/add-money")
    public Map<String, Object> addMoney(Authentication authentication,
                                        @Valid @RequestBody AddMoneyRequest request) {
        User user = walletService.addMoney(authentication.getName(), request.amount());
        return Map.of(
                "message", "Money added successfully",
                "balance", user.getWalletBalance());
    }
}
