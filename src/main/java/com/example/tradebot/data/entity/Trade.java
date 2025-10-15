package com.example.tradebot.data.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Trade {

    public enum Side { BUY, SELL }

    private Long id;
    private Long accountId;
    private String symbol;
    private Side side;
    private BigDecimal quantity;
    private BigDecimal price;
    private BigDecimal fee;
    private LocalDateTime executedAt;


    public Trade() {}
    public Trade(Long accountId, String symbol, Side side, BigDecimal quantity, BigDecimal price, BigDecimal fee, LocalDateTime executedAt) {
        this.accountId = accountId;
        this.symbol = symbol;
        this.side = side;
        this.quantity = quantity;
        this.price = price;
        this.fee = fee;
        this.executedAt = executedAt;
    }

    public Trade(Long id, Long accountId, String symbol, Side side, BigDecimal quantity, BigDecimal price, BigDecimal fee, LocalDateTime executedAt) {
        this.id = id;
        this.accountId = accountId;
        this.symbol = symbol;
        this.side = side;
        this.quantity = quantity;
        this.price = price;
        this.fee = fee;
        this.executedAt = executedAt;
    }

    public Long getId() {
        return id;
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

    public Side getSide() {
        return side;
    }

    public void setSide(Side side) {
        this.side = side;
    }

    public BigDecimal getQuantity() {
        return quantity;
    }

    public void setQuantity(BigDecimal quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public BigDecimal getFee() {
        return fee;
    }

    public void setFee(BigDecimal fee) {
        this.fee = fee;
    }

    public LocalDateTime getExecutedAt() {
        return executedAt;
    }

    public void setExecutedAt(LocalDateTime executedAt) {
        this.executedAt = executedAt;
    }
}
