package com.example.tradebot.service.impl;

import com.example.tradebot.dao.Interfaces.IAccountDao;
import com.example.tradebot.service.contracts.IAccountService;
import com.example.tradebot.dao.implementation.AccountDao;
import com.example.tradebot.data.entity.Account;
import com.example.tradebot.data.entity.Position;
import com.example.tradebot.data.entity.Trade;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AccountService implements IAccountService {

    private final IAccountDao accountDao;

    public AccountService(IAccountDao accountDao)
    {
        this.accountDao = accountDao;
    }

    public Account getFullAccount(Long accountId) {
        Account account = accountDao.getAccountById(accountId);

        List<Position> positions = accountDao.getPositionsByAccount(accountId);
        List<Trade> trades = accountDao.getTradesByAccount(accountId);

        account.setPositions(positions);
        account.setTrades(trades);

        return account;
    }

    public Account getAccountById(Long id) {
        return accountDao.getAccountById(id);
    }

    public List<Account> getAccountsByUserId(Long userId) {
        return accountDao.getAccountsByUserId(userId);
    }

    public Account createAccount(Account account) {
        return accountDao.saveOrUpdateAccount(account);
    }

    public Account updateAccount(Long id, Account updated) {
        Account existing = accountDao.getAccountById(id);
        if (existing == null) throw new RuntimeException("Account not found");
        existing.setMode(updated.getMode());
        existing.setCurrency(updated.getCurrency());
        existing.setBalance(updated.getBalance());
        existing.setReserved(updated.getReserved());
        return accountDao.saveOrUpdateAccount(existing);
    }

    public void deleteAccount(Long accountId) {
        Account existing = accountDao.getAccountById(accountId);
        if (existing == null) {
            throw new RuntimeException("Account with id " + accountId + " not found");
        }

        accountDao.deleteAccount(accountId);
    }
}
