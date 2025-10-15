package com.example.tradebot.service.impl;

import com.example.tradebot.dao.Interfaces.IAccountDao;
import com.example.tradebot.dao.Interfaces.IUserDao;
import com.example.tradebot.dto.RegisterUserDto;
import com.example.tradebot.dto.UserResponseDto;
import com.example.tradebot.service.contracts.IUserService;
import com.example.tradebot.data.entity.Account;
import com.example.tradebot.data.entity.User;

import java.math.BigDecimal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService implements IUserService {

    private final IUserDao userDao;
    private final IAccountDao accountDao;
    private final PasswordEncoder passwordEncoder;

    public UserService(IUserDao userDao, IAccountDao accountDao, PasswordEncoder passwordEncoder){
        this.userDao = userDao;
        this.accountDao = accountDao;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public UserResponseDto registerUser(RegisterUserDto dto) {

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setEmail(dto.getEmail());
        user.setPasswordHash(passwordEncoder.encode(dto.getPassword()));

        User savedUser = userDao.save(user);

        Account training = new Account();
        training.setUserId(savedUser.getId());
        training.setMode(Account.Mode.TRAINING);
        training.setBalance(BigDecimal.valueOf(100_000));
        training.setReserved(BigDecimal.ZERO);
        accountDao.saveOrUpdateAccount(training);

        Account real = new Account();
        real.setUserId(savedUser.getId());
        real.setMode(Account.Mode.REAL);
        real.setBalance(BigDecimal.ZERO);
        real.setReserved(BigDecimal.ZERO);
        accountDao.saveOrUpdateAccount(real);

        UserResponseDto response = new UserResponseDto();
        response.setId(savedUser.getId());
        response.setUsername(savedUser.getUsername());
        response.setEmail(savedUser.getEmail());

        return response;
    }
}
