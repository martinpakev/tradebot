package com.example.tradebot.service.impl;

import com.example.tradebot.dao.implementation.UserDao;
import com.example.tradebot.data.entity.User;
import com.example.tradebot.dto.JwtResponseDto;
import com.example.tradebot.dto.LoginRequestDto;
import com.example.tradebot.security.JwtTokenProvider;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthenticationServiceTest {

    private UserDao userDao;
    private JwtTokenProvider jwtTokenProvider;
    private AuthenticationService authService;
    private BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @BeforeEach
    void setUp() {
        userDao = mock(UserDao.class);
        jwtTokenProvider = mock(JwtTokenProvider.class);
        authService = new AuthenticationService(userDao, jwtTokenProvider);
    }

    @Test
    void login_Success() {
        LoginRequestDto dto = new LoginRequestDto();
        dto.setEmail("test@example.com");
        dto.setPassword("password");

        User user = new User();
        user.setId(1L);
        user.setUsername("testuser");
        user.setEmail("test@example.com");
        user.setPasswordHash(passwordEncoder.encode("password"));

        when(userDao.getUserByEmail("test@example.com")).thenReturn(user);
        when(jwtTokenProvider.generateToken(1L, "testuser")).thenReturn("fake-jwt-token");

        JwtResponseDto response = authService.login(dto);

        assertEquals(1L, response.getUserId());
        assertEquals("testuser", response.getUsername());
        assertEquals("test@example.com", response.getEmail());
        assertEquals("fake-jwt-token", response.getToken());
    }

    @Test
    void login_InvalidEmail() {
        LoginRequestDto dto = new LoginRequestDto();
        dto.setEmail("wrong@example.com");
        dto.setPassword("password");

        when(userDao.getUserByEmail("wrong@example.com")).thenReturn(null);

        RuntimeException ex = assertThrows(RuntimeException.class, () -> authService.login(dto));
        assertEquals("Invalid email or password", ex.getMessage());
    }

    @Test
    void login_InvalidPassword() {
        LoginRequestDto dto = new LoginRequestDto();
        dto.setEmail("test@example.com");
        dto.setPassword("wrongpass");

        User user = new User();
        user.setId(1L);
        user.setUsername("testuser");
        user.setEmail("test@example.com");
        user.setPasswordHash(passwordEncoder.encode("password"));

        when(userDao.getUserByEmail("test@example.com")).thenReturn(user);

        RuntimeException ex = assertThrows(RuntimeException.class, () -> authService.login(dto));
        assertEquals("Invalid email or password", ex.getMessage());
    }
}