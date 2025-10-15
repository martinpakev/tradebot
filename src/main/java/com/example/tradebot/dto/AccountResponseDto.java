package com.example.tradebot.dto;

import com.example.tradebot.data.entity.Account;

import java.math.BigDecimal;

public class AccountResponseDto {
    private Long id;
    private Long userId;
    private Account.Mode mode; // REAL / TRAINING
    private String currency;
    private BigDecimal balance;
    private BigDecimal reserved;

    // getters и setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public Account.Mode getMode() {
        return mode;
    }

    public void setMode(Account.Mode mode) {
        this.mode = mode;
    }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }
    public BigDecimal getReserved() { return reserved; }
    public void setReserved(BigDecimal reserved) { this.reserved = reserved; }
}
