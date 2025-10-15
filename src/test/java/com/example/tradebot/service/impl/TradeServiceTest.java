package com.example.tradebot.service.impl;

import com.example.tradebot.dao.Interfaces.IAccountDao;
import com.example.tradebot.dao.Interfaces.ITradeDao;
import com.example.tradebot.data.entity.Account;
import com.example.tradebot.data.entity.Position;
import com.example.tradebot.dto.TradeRequestDto;
import com.example.tradebot.dto.TradeResponseDto;
import com.example.tradebot.service.contracts.IPositionService;
import com.example.tradebot.service.contracts.ITradeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class TradeServiceTest {

    private ITradeDao tradeDao;
    private IAccountDao accountDao;
    private IPositionService positionService;
    private ITradeService tradeService;

    @BeforeEach
    void setUp() {
        tradeDao = mock(ITradeDao.class);
        accountDao = mock(IAccountDao.class);
        positionService = mock(IPositionService.class);
        tradeService = new TradeService(tradeDao, accountDao, positionService);

        Account mockAccount = new Account();
        mockAccount.setId(1L);
        mockAccount.setBalance(BigDecimal.valueOf(100000));
        mockAccount.setReserved(BigDecimal.ZERO);

        when(accountDao.getAccountById(1L)).thenReturn(mockAccount);
    }

    @Test
    void testExecuteBuyTrade() {
        TradeRequestDto request = new TradeRequestDto();
        request.setAccountId(1L);
        request.setSymbol("BTCUSD");
        request.setSide("BUY");
        request.setPrice(BigDecimal.valueOf(50000));
        request.setQuantity(BigDecimal.valueOf(0.01));

        TradeResponseDto response = tradeService.executeTrade(request);

        assertNotNull(response);
        assertEquals("BTCUSD", response.getSymbol());
        assertEquals("BUY", response.getSide());
        assertEquals(BigDecimal.valueOf(0.01), response.getQuantity());
        assertEquals(BigDecimal.valueOf(50000), response.getPrice());
        assertTrue(response.getFee().compareTo(BigDecimal.ZERO) > 0);

        verify(tradeDao, times(1)).saveTrade(any());
        verify(positionService, times(1))
                .updateOrCreatePosition(1L, "BTCUSD", request.getQuantity(), request.getPrice());
        verify(accountDao, times(1)).saveOrUpdateAccount(any());
    }

    @Test
    void testExecuteSellTrade() {
        TradeRequestDto request = new TradeRequestDto();
        request.setAccountId(1L);
        request.setSymbol("ETHUSD");
        request.setSide("SELL");
        request.setPrice(BigDecimal.valueOf(3000));
        request.setQuantity(BigDecimal.valueOf(0.5));

        Position mockPos = new Position();
        mockPos.setAccountId(1L);
        mockPos.setSymbol("ETHUSD");
        mockPos.setQuantity(BigDecimal.valueOf(1));
        mockPos.setAvgPrice(BigDecimal.valueOf(2000));

        when(positionService.findByAccountIdAndSymbol(1L, "ETHUSD")).thenReturn(mockPos);

        TradeResponseDto response = tradeService.executeTrade(request);

        assertNotNull(response);
        assertEquals("ETHUSD", response.getSymbol());
        assertEquals("SELL", response.getSide());
        assertEquals(BigDecimal.valueOf(0.5), response.getQuantity());
        assertEquals(BigDecimal.valueOf(3000), response.getPrice());
        assertTrue(response.getFee().compareTo(BigDecimal.ZERO) > 0);

        verify(tradeDao, times(1)).saveTrade(any());
        verify(positionService, times(1))
                .updateOrCreatePosition(1L, "ETHUSD", request.getQuantity().negate(), request.getPrice());
        verify(accountDao, times(1)).saveOrUpdateAccount(any());
    }

    @Test
    void testExecuteTrade_InvalidSide() {
        TradeRequestDto request = new TradeRequestDto();
        request.setAccountId(1L);
        request.setSymbol("BTCUSD");
        request.setSide("HOLD");
        request.setPrice(BigDecimal.valueOf(50000));
        request.setQuantity(BigDecimal.valueOf(0.01));

        RuntimeException ex = assertThrows(RuntimeException.class,
                () -> tradeService.executeTrade(request));

        assertEquals("Invalid trade side: HOLD", ex.getMessage());
        verify(tradeDao, never()).saveTrade(any());
        verify(positionService, never()).updateOrCreatePosition(anyLong(), anyString(), any(), any());
        verify(accountDao, never()).saveOrUpdateAccount(any());
    }
}
