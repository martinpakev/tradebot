package com.example.tradebot.service.impl;

import com.example.tradebot.dao.Interfaces.IPositionDao;
import com.example.tradebot.dao.implementation.PositionDao;
import com.example.tradebot.data.entity.Position;
import com.example.tradebot.service.contracts.IPositionService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class PositionService implements IPositionService {

    private final IPositionDao positionDao;

    public PositionService(IPositionDao positionDao){
        this.positionDao = positionDao;
    }

    @Override
    public void saveOrUpdatePosition(Position position) {
        positionDao.saveOrUpdatePosition(position);
    }

    @Override
    public List<Position> getPositionsByAccount(Long accountId){
        return positionDao.getPositionsByAccount(accountId);
    }

    @Override
    public void updatePosition(Long positionId, BigDecimal tradeQuantity, BigDecimal tradePrice) {
        if (positionId == null) {
            throw new IllegalArgumentException("Position ID cannot be null");
        }

        // вземаме позицията по id
        Position existing = positionDao.getPositionById(positionId);
        if (existing == null) {
            throw new RuntimeException("Position with ID " + positionId + " not found");
        }

        BigDecimal newQuantity = existing.getQuantity().add(tradeQuantity);

        BigDecimal newAvgPrice;
        if (newQuantity.compareTo(BigDecimal.ZERO) > 0 && tradeQuantity.compareTo(BigDecimal.ZERO) > 0) {
            newAvgPrice = (existing.getQuantity().multiply(existing.getAvgPrice())
                    .add(tradeQuantity.multiply(tradePrice)))
                    .divide(newQuantity, 8, BigDecimal.ROUND_HALF_UP);
        } else {
            newAvgPrice = existing.getAvgPrice();
        }

        existing.setQuantity(newQuantity);
        existing.setAvgPrice(newAvgPrice);
        existing.setUpdatedAt(LocalDateTime.now());

        positionDao.saveOrUpdatePosition(existing);
    }

    @Override
    public void updateOrCreatePosition(Long accountId, String symbol, BigDecimal tradeQuantity, BigDecimal tradePrice) {
        Position existing = positionDao.findByAccountIdAndSymbol(accountId, symbol);

        if (existing == null) {
            // Създаваме нова позиция
            Position newPos = new Position();
            newPos.setAccountId(accountId);
            newPos.setSymbol(symbol);
            newPos.setQuantity(tradeQuantity);
            newPos.setAvgPrice(tradePrice);
            newPos.setUpdatedAt(LocalDateTime.now());
            saveOrUpdatePosition(newPos);
        } else {
            // Актуализираме съществуващата позиция
            BigDecimal newQuantity = existing.getQuantity().add(tradeQuantity);
            BigDecimal newAvgPrice;

            if (tradeQuantity.compareTo(BigDecimal.ZERO) > 0) { // BUY
                BigDecimal currentValue = existing.getAvgPrice().multiply(existing.getQuantity());
                BigDecimal addedValue = tradeQuantity.multiply(tradePrice);
                newAvgPrice = (currentValue.add(addedValue))
                        .divide(newQuantity, 8, BigDecimal.ROUND_HALF_UP);
            } else {
                newAvgPrice = existing.getAvgPrice(); // SELL – avgPrice остава същата
            }

            existing.setQuantity(newQuantity);
            existing.setAvgPrice(newAvgPrice);
            existing.setUpdatedAt(LocalDateTime.now());
            saveOrUpdatePosition(existing);
        }
    }

    @Override
    public Position findByAccountIdAndSymbol(Long accountId, String symbol) {
        return positionDao.findByAccountIdAndSymbol(accountId, symbol);
    }
}
