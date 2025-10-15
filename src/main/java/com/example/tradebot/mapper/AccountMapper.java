package com.example.tradebot.mapper;

import com.example.tradebot.data.entity.Account;
import com.example.tradebot.dto.AccountRequestDto;
import com.example.tradebot.dto.AccountResponseDto;

import java.math.BigDecimal;

public class AccountMapper {

    public static AccountResponseDto toResponse(Account account) {
        AccountResponseDto dto = new AccountResponseDto();
        dto.setId(account.getId());
        dto.setUserId(account.getUserId());
        dto.setMode(account.getMode());
        dto.setCurrency(account.getCurrency());
        dto.setBalance(account.getBalance());
        dto.setReserved(account.getReserved());
        return dto;
    }

    public static Account fromRequest(AccountRequestDto dto) {
        Account account = new Account();
        account.setUserId(dto.getUserId());
        account.setMode(Account.Mode.valueOf(dto.getMode().toUpperCase()));
        account.setCurrency(dto.getCurrency());
        account.setBalance(dto.getBalance());
        account.setReserved(BigDecimal.ZERO);
        return account;
    }
}
