package com.example.tradebot.service.impl;

import com.example.tradebot.dao.Interfaces.IAccountDao;
import com.example.tradebot.dao.Interfaces.ITradeDao;
import com.example.tradebot.dao.implementation.AccountDao;
import com.example.tradebot.dao.implementation.TradeDao;
import com.example.tradebot.data.entity.Account;
import com.example.tradebot.data.entity.Position;
import com.example.tradebot.data.entity.Trade;
import com.example.tradebot.dto.TradeRequestDto;
import com.example.tradebot.dto.TradeResponseDto;
import com.example.tradebot.mapper.TradeMapper;
import com.example.tradebot.service.contracts.IPositionService;
import com.example.tradebot.service.contracts.ITradeService;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class TradeService implements ITradeService {
    private final ITradeDao tradeDao;
    private final IAccountDao accountDao;
    private final IPositionService positionService;

    public TradeService(ITradeDao tradeDao, IAccountDao accountDao, IPositionService positionService) {
        this.tradeDao = tradeDao;
        this.accountDao = accountDao;
        this.positionService = positionService;
    }

    @Override
    public List<Trade> getTradesForAccount(Long accountId) {
        return tradeDao.getTradesByAccount(accountId);
    }

    @Override
    public TradeResponseDto executeTrade(TradeRequestDto request) {
        Trade.Side side;
        try {
            side = Trade.Side.valueOf(request.getSide().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid trade side: " + request.getSide());
        }

        // Калкулираме fee (0.1%) и го заобляме до 8 знака
        BigDecimal fee = request.getPrice()
                .multiply(request.getQuantity())
                .multiply(BigDecimal.valueOf(0.001))
                .setScale(8, RoundingMode.HALF_UP);

        Trade trade = new Trade(
                null,
                request.getAccountId(),
                request.getSymbol(),
                side,
                request.getQuantity(),
                request.getPrice(),
                fee,
                LocalDateTime.now()
        );

        tradeDao.saveTrade(trade);

        updateAccountBalances(request, side, fee);

        updatePositionAfterTrade(request);

        return TradeMapper.toResponse(trade);
    }

    private void updatePositionAfterTrade(TradeRequestDto request) {
        // определяме quantity за актуализация
        BigDecimal tradeQuantity = request.getSide().equalsIgnoreCase("BUY")
                ? request.getQuantity()
                : request.getQuantity().negate(); // SELL намалява quantity

        BigDecimal tradePrice = request.getPrice();

        positionService.updateOrCreatePosition(
                request.getAccountId(),
                request.getSymbol(),
                tradeQuantity,
                tradePrice
        );
    }

    private void updateAccountBalances(TradeRequestDto request, Trade.Side side, BigDecimal fee) {
        Account account = accountDao.getAccountById(request.getAccountId());
        if (account == null) {
            throw new RuntimeException("Account not found: " + request.getAccountId());
        }

        BigDecimal tradeValue = request.getPrice().multiply(request.getQuantity());

        if (side == Trade.Side.BUY) {
            // Намаляваме наличния баланс
            account.setBalance(account.getBalance().subtract(tradeValue).subtract(fee));

            // Увеличаваме reserved (стойността на закупения актив)
            account.setReserved(account.getReserved().add(tradeValue));
        } else {
            // SELL: освобождаваме reserved (по quantity * avgPrice)
            Position pos = positionService.findByAccountIdAndSymbol(
                    request.getAccountId(),
                    request.getSymbol()
            );
            if (pos == null || pos.getQuantity().compareTo(request.getQuantity()) < 0) {
                throw new RuntimeException("Not enough quantity to sell!");
            }

            BigDecimal costBasis = pos.getAvgPrice().multiply(request.getQuantity());

            account.setReserved(account.getReserved().subtract(costBasis));

            account.setBalance(account.getBalance().add(tradeValue).subtract(fee));
        }

        accountDao.saveOrUpdateAccount(account);
    }
}
