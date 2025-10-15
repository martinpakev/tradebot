package com.example.tradebot.service.contracts;

import com.example.tradebot.data.entity.Position;

import java.math.BigDecimal;
import java.util.List;

public interface IPositionService {

     void saveOrUpdatePosition(Position position);

     List<Position> getPositionsByAccount(Long accountId);

     void updatePosition(Long positionId, BigDecimal tradeQuantity, BigDecimal tradePrice);

     void updateOrCreatePosition(Long accountId, String symbol, BigDecimal tradeQuantity, BigDecimal tradePrice);

     Position findByAccountIdAndSymbol(Long accountId, String symbol);

}
