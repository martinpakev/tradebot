package com.example.tradebot.service.impl;

import com.example.tradebot.dao.Interfaces.IAccountDao;
import com.example.tradebot.data.entity.Account;
import com.example.tradebot.data.entity.Position;
import com.example.tradebot.dto.TradeRequestDto;
import com.example.tradebot.service.contracts.IPositionService;
import com.example.tradebot.service.contracts.ITradeService;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class TradingBotService {

    private final ITradeService tradeService;
    private final IAccountDao accountDao;
    private final IPositionService positionService;
    private final RestTemplate restTemplate = new RestTemplate();

    private final Map<Long, Boolean> botStatus = new ConcurrentHashMap<>();

    private final Map<String, Queue<BigDecimal>> historicalData = new HashMap<>();

    public TradingBotService(ITradeService tradeService, IAccountDao accountDao, IPositionService positionService) {
        this.tradeService = tradeService;
        this.accountDao = accountDao;
        this.positionService = positionService;

        loadHistoricalData();
    }


    @Async
    public void startBot(Long accountId, String symbol) {
        botStatus.put(accountId, true);

        while (botStatus.getOrDefault(accountId, false)) {
            try {
                runBot(accountId, symbol);
                Thread.sleep(10000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                botStatus.put(accountId, false);
            }
        }
    }


    public void stopBot(Long accountId) {
        botStatus.put(accountId, false);
    }


    void runBot(Long accountId, String symbol) {
        try {
            Account account = accountDao.getAccountById(accountId);
            if (account == null) return;

            BigDecimal currentPrice;

            if (account.getMode() == Account.Mode.REAL) {
                // Live mode
                currentPrice = fetchPriceFromApi(symbol, account.getCurrency());
            } else {
                // Training mode
                currentPrice = fetchHistoricalPrice(symbol);
            }

            if (currentPrice == null) return;

            BigDecimal thresholdBuy = currentPrice.multiply(BigDecimal.valueOf(0.95));
            BigDecimal thresholdSell = currentPrice.multiply(BigDecimal.valueOf(1.05));

            Position position = positionService.findByAccountIdAndSymbol(accountId, symbol + account.getCurrency());

            TradeRequestDto request = new TradeRequestDto();
            request.setAccountId(accountId);
            request.setSymbol(symbol.toUpperCase() + account.getCurrency());
            request.setPrice(currentPrice);

            // BUY: 10% от наличния баланс
            if (currentPrice.compareTo(thresholdBuy) < 0) {
                BigDecimal usdToInvest = account.getBalance().multiply(BigDecimal.valueOf(0.10));
                if (usdToInvest.compareTo(BigDecimal.ZERO) > 0) {
                    BigDecimal quantity = usdToInvest.divide(currentPrice, 8, BigDecimal.ROUND_HALF_UP);
                    request.setQuantity(quantity);
                    request.setSide("BUY");
                    tradeService.executeTrade(request);
                    System.out.println("Executed BUY of " + quantity + " " + symbol + " at " + currentPrice);
                }
            }
            // SELL: 10% от позицията
            else if (currentPrice.compareTo(thresholdSell) > 0 && position != null) {
                BigDecimal sellQuantity = position.getQuantity().multiply(BigDecimal.valueOf(0.10));
                if (sellQuantity.compareTo(BigDecimal.ZERO) > 0) {
                    request.setQuantity(sellQuantity);
                    request.setSide("SELL");
                    tradeService.executeTrade(request);
                    System.out.println("Executed SELL of " + sellQuantity + " " + symbol + " at " + currentPrice);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }


    private BigDecimal fetchPriceFromApi(String cryptoSymbol, String vsCurrency) {
        String url = String.format(
                "https://api.coingecko.com/api/v3/simple/price?ids=%s&vs_currencies=%s",
                cryptoSymbol, vsCurrency
        );

        try {
            Map<?, ?> response = restTemplate.getForObject(url, Map.class);
            if (response != null && response.containsKey(cryptoSymbol)) {
                Double price = (Double) ((Map<?, ?>) response.get(cryptoSymbol)).get(vsCurrency);
                return BigDecimal.valueOf(price);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    private BigDecimal fetchHistoricalPrice(String symbol) {
        Queue<BigDecimal> queue = historicalData.get(symbol.toUpperCase());
        if (queue != null && !queue.isEmpty()) {
            return queue.poll(); // връща следващата цена
        }
        return null;
    }


    private void loadHistoricalData() {
        // Примерни фиктивни данни за BTC и ETH
        Queue<BigDecimal> btcPrices = new LinkedList<>(Arrays.asList(
                BigDecimal.valueOf(48000),
                BigDecimal.valueOf(48500),
                BigDecimal.valueOf(49000),
                BigDecimal.valueOf(49500),
                BigDecimal.valueOf(50000)
        ));
        historicalData.put("BTC", btcPrices);

        Queue<BigDecimal> ethPrices = new LinkedList<>(Arrays.asList(
                BigDecimal.valueOf(3000),
                BigDecimal.valueOf(3050),
                BigDecimal.valueOf(3100),
                BigDecimal.valueOf(3150),
                BigDecimal.valueOf(3200)
        ));
        historicalData.put("ETH", ethPrices);
    }
}
