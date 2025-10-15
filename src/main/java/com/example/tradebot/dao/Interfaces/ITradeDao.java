package com.example.tradebot.dao.Interfaces;

import com.example.tradebot.data.entity.Trade;

import java.util.List;

public interface ITradeDao {

    List<Trade> getTradesByAccount(Long accountId);

    void saveTrade(Trade trade);
}
