package com.example.tradebot.dao.Interfaces;

import com.example.tradebot.data.entity.Account;
import com.example.tradebot.data.entity.Position;
import com.example.tradebot.data.entity.Trade;

import java.util.List;

public interface IAccountDao {

    Account getAccountById(Long accountId);

    List<Account> getAccountsByUserId(Long userId);

    Account saveOrUpdateAccount(Account account);

    List<Position> getPositionsByAccount(Long accountId);

    List<Trade> getTradesByAccount(Long accountId);

    void deleteAccount(Long accountId);
}
