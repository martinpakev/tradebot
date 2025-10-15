package com.example.tradebot.service.impl;

import com.example.tradebot.dao.implementation.UserDao;
import com.example.tradebot.data.entity.User;
import com.example.tradebot.dto.JwtResponseDto;
import com.example.tradebot.dto.LoginRequestDto;
import com.example.tradebot.security.JwtTokenProvider;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthenticationService {
    private final UserDao userDao;
    private final JwtTokenProvider jwtTokenProvider;
    private final BCryptPasswordEncoder passwordEncoder;

    public AuthenticationService(UserDao userDao, JwtTokenProvider jwtTokenProvider) {
        this.userDao = userDao;
        this.jwtTokenProvider = jwtTokenProvider;
        this.passwordEncoder = new BCryptPasswordEncoder();
    }

    public JwtResponseDto login(LoginRequestDto dto) {
        User user = userDao.getUserByEmail(dto.getEmail());
        if (user == null) throw new RuntimeException("Invalid email or password");

        if (!passwordEncoder.matches(dto.getPassword(), user.getPasswordHash())) {
            throw new RuntimeException("Invalid email or password");
        }

        String token = jwtTokenProvider.generateToken(user.getId(), user.getUsername());

        JwtResponseDto response = new JwtResponseDto();
        response.setToken(token);
        response.setUserId(user.getId());
        response.setUsername(user.getUsername());
        response.setEmail(user.getEmail());

        return response;
    }
}
