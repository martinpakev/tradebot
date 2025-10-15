package com.example.tradebot.mapper;

import com.example.tradebot.data.entity.Trade;
import com.example.tradebot.dto.TradeResponseDto;


public class TradeMapper {
    public static TradeResponseDto toResponse(Trade trade) {
        TradeResponseDto response = new TradeResponseDto();
        response.setId(trade.getId());
        response.setSymbol(trade.getSymbol());
        response.setSide(trade.getSide().name());
        response.setQuantity(trade.getQuantity());
        response.setPrice(trade.getPrice());
        response.setFee(trade.getFee());
        response.setExecutedAt(trade.getExecutedAt());

        return response;
    }
}
