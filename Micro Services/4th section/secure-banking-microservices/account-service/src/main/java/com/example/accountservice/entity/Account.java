package com.example.accountservice.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;

import java.math.BigDecimal;

@Entity
@Table(name = "accounts")
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, updatable = false)
    private String accountNumber;

    @Column(nullable = false)
    private String holderName;

    // AES-256-GCM encrypted value stored in the database, never returned in JSON
    @JsonIgnore
    @Column(nullable = false, length = 512)
    private String nationalIdEncrypted;

    // BCrypt hash of the PIN stored in the database, never returned in JSON
    @JsonIgnore
    @Column(nullable = false)
    private String pinHash;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal balance;

    // Accepted in the request only (write-only), never stored as plain text
    @Transient
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String nationalId;

    @Transient
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String pin;

    // Returned in the response only (masked value)
    @Transient
    private String maskedNationalId;

    public Account() {
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getAccountNumber() { return accountNumber; }
    public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }

    public String getHolderName() { return holderName; }
    public void setHolderName(String holderName) { this.holderName = holderName; }

    public String getNationalIdEncrypted() { return nationalIdEncrypted; }
    public void setNationalIdEncrypted(String nationalIdEncrypted) { this.nationalIdEncrypted = nationalIdEncrypted; }

    public String getPinHash() { return pinHash; }
    public void setPinHash(String pinHash) { this.pinHash = pinHash; }

    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }

    public String getNationalId() { return nationalId; }
    public void setNationalId(String nationalId) { this.nationalId = nationalId; }

    public String getPin() { return pin; }
    public void setPin(String pin) { this.pin = pin; }

    public String getMaskedNationalId() { return maskedNationalId; }
    public void setMaskedNationalId(String maskedNationalId) { this.maskedNationalId = maskedNationalId; }
}
