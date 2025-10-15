package com.example.tradebot.data.entity;

import java.math.BigDecimal;
import java.util.List;

public class Account {



    public enum Mode { REAL, TRAINING }

    private Long id;
    private Long userId;
    private Mode mode;
    private String currency;
    private BigDecimal balance;
    private BigDecimal reserved;

    private List<Trade> trades;
    private List<Position> positions;

    public Account(){}

    public Account(Long accountId, long l, Mode mode, String usd, BigDecimal zero) {
    }

    //  без id - за нови записи
    public Account(Long userId, Mode mode, String currency, BigDecimal balance) {
        this.userId = userId;
        this.mode = mode;
        this.currency = currency;
        this.balance = balance;
        this.reserved = BigDecimal.ZERO;
    }

    // с id - за вече съществуващи записи от базата
    public Account(Long id, Long userId, Mode mode, String currency, BigDecimal balance, BigDecimal reserved) {
        this.id = id;
        this.userId = userId;
        this.mode = mode;
        this.currency = currency;
        this.balance = balance;
        this.reserved = reserved;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Mode getMode() {
        return mode;
    }

    public void setMode(Mode mode) {
        this.mode = mode;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public BigDecimal getReserved() {
        return reserved;
    }

    public void setReserved(BigDecimal reserved) {
        this.reserved = reserved;
    }

    public List<Trade> getTrades() {
        return trades;
    }

    public void setTrades(List<Trade> trades) {
        this.trades = trades;
    }

    public List<Position> getPositions() {
        return positions;
    }

    public void setPositions(List<Position> positions) {
        this.positions = positions;
    }
}
