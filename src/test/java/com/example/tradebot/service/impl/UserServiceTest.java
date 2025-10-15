package com.example.tradebot.service.impl;

import com.example.tradebot.dao.implementation.AccountDao;
import com.example.tradebot.dao.implementation.UserDao;
import com.example.tradebot.data.entity.Account;
import com.example.tradebot.data.entity.User;
import com.example.tradebot.dto.RegisterUserDto;
import com.example.tradebot.dto.UserResponseDto;
import com.example.tradebot.service.contracts.IUserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserServiceTest {

    private UserDao userDao;
    private AccountDao accountDao;
    private PasswordEncoder passwordEncoder;
    private IUserService userService;

    @BeforeEach
    void setUp() {
        userDao = mock(UserDao.class);
        accountDao = mock(AccountDao.class);
        passwordEncoder = mock(PasswordEncoder.class);
        userService = new UserService(userDao, accountDao, passwordEncoder);
    }

    @Test
    void testRegisterUser_CreatesUserAndAccounts() {
        // Подготовка
        RegisterUserDto dto = new RegisterUserDto();
        dto.setUsername("testuser");
        dto.setEmail("test@example.com");
        dto.setPassword("plainPassword");

        User savedUser = new User();
        savedUser.setId(1L);
        savedUser.setUsername(dto.getUsername());
        savedUser.setEmail(dto.getEmail());
        savedUser.setPasswordHash("encodedPassword");

        when(passwordEncoder.encode(dto.getPassword())).thenReturn("encodedPassword");
        when(userDao.save(any(User.class))).thenReturn(savedUser);

        // Извикване на метода
        UserResponseDto response = userService.registerUser(dto);

        // Проверка на връщаните данни
        assertNotNull(response);
        assertEquals(savedUser.getId(), response.getId());
        assertEquals(savedUser.getUsername(), response.getUsername());
        assertEquals(savedUser.getEmail(), response.getEmail());

        // Проверка, че UserDao.save е извикан
        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userDao).save(userCaptor.capture());
        assertEquals("testuser", userCaptor.getValue().getUsername());
        assertEquals("test@example.com", userCaptor.getValue().getEmail());
        assertEquals("encodedPassword", userCaptor.getValue().getPasswordHash());

        // Проверка, че са създадени два акаунта
        ArgumentCaptor<Account> accountCaptor = ArgumentCaptor.forClass(Account.class);
        verify(accountDao, times(2)).saveOrUpdateAccount(accountCaptor.capture());

        // Проверка на акаунтите
        Account firstAccount = accountCaptor.getAllValues().get(0);
        Account secondAccount = accountCaptor.getAllValues().get(1);

        assertEquals(savedUser.getId(), firstAccount.getUserId());
        assertEquals(Account.Mode.TRAINING, firstAccount.getMode());
        assertEquals(BigDecimal.valueOf(100_000), firstAccount.getBalance());

        assertEquals(savedUser.getId(), secondAccount.getUserId());
        assertEquals(Account.Mode.REAL, secondAccount.getMode());
        assertEquals(BigDecimal.ZERO, secondAccount.getBalance());
    }
}
