package com.example.tradebot.service.contracts;

import com.example.tradebot.data.entity.Trade;
import com.example.tradebot.dto.TradeRequestDto;
import com.example.tradebot.dto.TradeResponseDto;

import java.util.List;

public interface ITradeService {


    List<Trade> getTradesForAccount(Long accountId);

    TradeResponseDto executeTrade(TradeRequestDto request);

}
