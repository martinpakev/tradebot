package com.example.tradebot.dao.Interfaces;

import com.example.tradebot.data.entity.Position;

import java.util.List;

public interface IPositionDao {

    Position getPositionById(Long positionId);

    List<Position> getPositionsByAccount(Long accountId);

    void saveOrUpdatePosition(Position position);

    Position findByAccountIdAndSymbol(Long accountId, String symbol);
}
