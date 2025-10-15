package com.example.tradebot.service.impl;

import com.example.tradebot.dao.implementation.PositionDao;
import com.example.tradebot.data.entity.Position;
import com.example.tradebot.service.contracts.IPositionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PositionServiceTest {

    private PositionDao positionDao;
    private IPositionService positionService;

    @BeforeEach
    void setUp() {
        positionDao = mock(PositionDao.class);
        positionService = new PositionService(positionDao);
    }

    @Test
    void updatePosition_BuyTrade_UpdatesQuantityAndAvgPrice() {
        Position pos = new Position();
        pos.setId(1L);
        pos.setQuantity(BigDecimal.valueOf(2));
        pos.setAvgPrice(BigDecimal.valueOf(100));

        when(positionDao.getPositionById(1L)).thenReturn(pos);

        positionService.updatePosition(1L, BigDecimal.valueOf(1), BigDecimal.valueOf(150));

        assertEquals(BigDecimal.valueOf(3), pos.getQuantity());
        assertEquals(BigDecimal.valueOf(116.66666667).setScale(8, BigDecimal.ROUND_HALF_UP), pos.getAvgPrice().setScale(8, BigDecimal.ROUND_HALF_UP));
        verify(positionDao).saveOrUpdatePosition(pos);
    }

    @Test
    void updateOrCreatePosition_NewPosition_CreatesPosition() {
        when(positionDao.findByAccountIdAndSymbol(1L, "BTC")).thenReturn(null);

        positionService.updateOrCreatePosition(1L, "BTC", BigDecimal.ONE, BigDecimal.valueOf(100));

        verify(positionDao).saveOrUpdatePosition(any(Position.class));
    }
}