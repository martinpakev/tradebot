package com.example.tradebot.service.contracts;

import com.example.tradebot.data.entity.Account;

import java.util.List;

public interface IAccountService {

     Account getFullAccount(Long accountId);

     Account getAccountById(Long id);

     List<Account> getAccountsByUserId(Long userId);

     Account createAccount(Account account);

     Account updateAccount(Long id, Account updated);

     void deleteAccount(Long accountId);
}
