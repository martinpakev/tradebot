package com.example.tradebot.dto;

import java.math.BigDecimal;

public class AccountRequestDto {
    private Long userId;
    private String mode; // REAL / TRAINING
    private String currency;
    private BigDecimal balance;

    // getters и setters
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getMode() { return mode; }
    public void setMode(String mode) { this.mode = mode; }
    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }
}
