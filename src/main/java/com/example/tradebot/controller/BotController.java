package com.example.tradebot.controller;

import com.example.tradebot.dto.StartBotDto;
import com.example.tradebot.service.impl.TradingBotService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bot")
public class BotController {

    private final TradingBotService tradingBotService;

    public BotController(TradingBotService tradingBotService) {
        this.tradingBotService = tradingBotService;
    }

    @PostMapping("/start")
    public ResponseEntity<String> startBot(@RequestBody StartBotDto dto) {
        tradingBotService.startBot(dto.getAccountId(), dto.getSymbol());
        return ResponseEntity.ok("Bot started for " + dto.getSymbol());
    }

    @PostMapping("/stop")
    public ResponseEntity<String> stopBot(@RequestParam Long accountId) {
        tradingBotService.stopBot(accountId);
        return ResponseEntity.ok("Bot stopped for account " + accountId);
    }
}