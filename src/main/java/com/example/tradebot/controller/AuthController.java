package com.example.tradebot.controller;

import com.example.tradebot.dto.JwtResponseDto;
import com.example.tradebot.dto.LoginRequestDto;
import com.example.tradebot.service.impl.AuthenticationService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.validation.Valid;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthenticationService authService;

    public AuthController(AuthenticationService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<JwtResponseDto> login(@Valid @RequestBody LoginRequestDto dto) {
        JwtResponseDto response = authService.login(dto);
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}
