package com.example.tradebot.controller;

import com.example.tradebot.data.entity.Trade;
import com.example.tradebot.dto.TradeRequestDto;
import com.example.tradebot.dto.TradeResponseDto;
import com.example.tradebot.mapper.TradeMapper;
import com.example.tradebot.service.contracts.ITradeService;
import com.example.tradebot.service.impl.TradeService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/trades")
public class TradeController {

    private final ITradeService tradeService;

    public TradeController(ITradeService tradeService) {
        this.tradeService = tradeService;
    }

    @GetMapping("/{accountId}")
    public List<TradeResponseDto> getTradesByAccount(@PathVariable Long accountId){
        List<Trade> trades = tradeService.getTradesForAccount(accountId);
        return trades.stream()
                .map(TradeMapper::toResponse)
                .toList();
    }


    @PostMapping
    public ResponseEntity<TradeResponseDto> executeTrade(@RequestBody TradeRequestDto request) {
        TradeResponseDto response = tradeService.executeTrade(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
