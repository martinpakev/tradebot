package com.example.tradebot.dao.Interfaces;

import com.example.tradebot.data.entity.User;

public interface IUserDao {

    User save(User user);

    User findById(Long id);

    User findByUsername(String username);

    User getUserByEmail(String email);
}
