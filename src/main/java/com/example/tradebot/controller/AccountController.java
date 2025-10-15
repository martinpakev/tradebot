package com.example.tradebot.controller;

import com.example.tradebot.data.entity.Account;
import com.example.tradebot.dto.AccountRequestDto;
import com.example.tradebot.dto.AccountResponseDto;
import com.example.tradebot.mapper.AccountMapper;
import com.example.tradebot.service.contracts.IAccountService;
import com.example.tradebot.service.impl.AccountService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final IAccountService accountService;

    public AccountController(IAccountService accountService){
        this.accountService = accountService;
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<AccountResponseDto>> getAccountsByUser(@PathVariable Long userId) {
        List<Account> accounts = accountService.getAccountsByUserId(userId);
        List<AccountResponseDto> dtoList = accounts.stream()
                .map(AccountMapper::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(dtoList);
    }


    @GetMapping("/{accountId}")
    public ResponseEntity<AccountResponseDto> getFullAccount(@PathVariable Long accountId) {
        Account account = accountService.getFullAccount(accountId);
        return ResponseEntity.ok(AccountMapper.toResponse(account));
    }

    @PostMapping
    public ResponseEntity<AccountResponseDto> createAccount(@RequestBody AccountRequestDto dto) {
        Account account = AccountMapper.fromRequest(dto);
        Account saved = accountService.createAccount(account);
        return ResponseEntity.status(HttpStatus.CREATED).body(AccountMapper.toResponse(saved));
    }

    @PutMapping("/{accountId}")
    public ResponseEntity<AccountResponseDto> updateAccount(@PathVariable Long accountId,
                                                            @RequestBody AccountRequestDto dto) {
        Account updated = AccountMapper.fromRequest(dto);
        Account saved = accountService.updateAccount(accountId, updated);
        return ResponseEntity.ok(AccountMapper.toResponse(saved));
    }

    @DeleteMapping("/{accountId}")
    public ResponseEntity<Void> deleteAccount(@PathVariable Long accountId) {
        accountService.deleteAccount(accountId);
        return ResponseEntity.noContent().build();
    }
}
