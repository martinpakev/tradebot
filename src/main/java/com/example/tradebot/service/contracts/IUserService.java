package com.example.tradebot.service.contracts;

import com.example.tradebot.data.entity.User;
import com.example.tradebot.dto.RegisterUserDto;
import com.example.tradebot.dto.UserResponseDto;

public interface IUserService {

     UserResponseDto registerUser(RegisterUserDto dto);
}
