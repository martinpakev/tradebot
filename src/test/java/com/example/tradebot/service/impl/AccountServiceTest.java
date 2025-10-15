package com.example.tradebot.service.impl;
import com.example.tradebot.dao.implementation.AccountDao;
import com.example.tradebot.data.entity.Account;
import com.example.tradebot.data.entity.Position;
import com.example.tradebot.data.entity.Trade;
import com.example.tradebot.service.contracts.IAccountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;


class AccountServiceTest {

    private AccountDao accountDao;
    private IAccountService accountService;

    @BeforeEach
    void setUp() {
        accountDao = mock(AccountDao.class);
        accountService = new AccountService(accountDao);
    }

    @Test
    void testGetFullAccount() {
        Long accountId = 1L;

        Account account = new Account(accountId, 1L, Account.Mode.TRAINING, "USD", BigDecimal.valueOf(1000), BigDecimal.ZERO);
        List<Position> positions = Arrays.asList(new Position(1L, accountId, "BTCUSD", BigDecimal.ONE, BigDecimal.valueOf(50000), null));
        List<Trade> trades = Arrays.asList(new Trade());

        when(accountDao.getAccountById(accountId)).thenReturn(account);
        when(accountDao.getPositionsByAccount(accountId)).thenReturn(positions);
        when(accountDao.getTradesByAccount(accountId)).thenReturn(trades);

        Account fullAccount = accountService.getFullAccount(accountId);

        assertEquals(accountId, fullAccount.getId());
        assertEquals(positions, fullAccount.getPositions());
        assertEquals(trades, fullAccount.getTrades());

        verify(accountDao).getAccountById(accountId);
        verify(accountDao).getPositionsByAccount(accountId);
        verify(accountDao).getTradesByAccount(accountId);
    }

    @Test
    void testCreateAccount() {
        Account account = new Account(null, 1L, Account.Mode.REAL, "USD", BigDecimal.ZERO);
        Account saved = new Account(1L, 1L, Account.Mode.REAL, "USD", BigDecimal.ZERO);

        when(accountDao.saveOrUpdateAccount(account)).thenReturn(saved);

        Account result = accountService.createAccount(account);
        assertEquals(saved.getId(), result.getId());
        verify(accountDao).saveOrUpdateAccount(account);
    }

    @Test
    void testUpdateAccount_AccountNotFound() {
        Long accountId = 1L;
        Account updated = new Account();
        when(accountDao.getAccountById(accountId)).thenReturn(null);

        RuntimeException exception = assertThrows(RuntimeException.class,
                () -> accountService.updateAccount(accountId, updated));
        assertEquals("Account not found", exception.getMessage());
    }

    @Test
    void testDeleteAccount() {
        Long accountId = 1L;
        Account account = new Account(accountId, 1L, Account.Mode.REAL, "USD", BigDecimal.ZERO);

        when(accountDao.getAccountById(accountId)).thenReturn(account);

        accountService.deleteAccount(accountId);

        verify(accountDao).deleteAccount(accountId);
    }
}