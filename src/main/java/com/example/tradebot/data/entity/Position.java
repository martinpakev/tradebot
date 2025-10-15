package com.example.tradebot.data.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Position {

    private Long id;
    private Long accountId;
    private String symbol;
    private BigDecimal quantity;
    private BigDecimal avgPrice;
    private LocalDateTime updatedAt;

    public Position() {}

    public Position(Long accountId, String symbol, BigDecimal quantity, BigDecimal avgPrice, LocalDateTime updatedAt) {
        this.accountId = accountId;
        this.symbol = symbol;
        this.quantity = quantity;
        this.avgPrice = avgPrice;
        this.updatedAt = updatedAt;
    }


    public Position(Long id, Long accountId, String symbol, BigDecimal quantity, BigDecimal avgPrice, LocalDateTime updatedAt) {
        this.id = id;
        this.accountId = accountId;
        this.symbol = symbol;
        this.quantity = quantity;
        this.avgPrice = avgPrice;
        this.updatedAt = updatedAt;
    }

    //Getters & Setters


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getAccountId() {
        return accountId;
    }

    public void setAccountId(Long accountId) {
        this.accountId = accountId;
    }

    public String getSymbol() {
        return symbol;
    }

    public void setSymbol(String symbol) {
        this.symbol = symbol;
    }

    public BigDecimal getQuantity() {
        return quantity;
    }

    public void setQuantity(BigDecimal quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getAvgPrice() {
        return avgPrice;
    }

    public void setAvgPrice(BigDecimal avgPrice) {
        this.avgPrice = avgPrice;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
