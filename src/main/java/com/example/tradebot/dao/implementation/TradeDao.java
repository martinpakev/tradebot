package com.example.tradebot.dao.implementation;

import com.example.tradebot.dao.Interfaces.ITradeDao;
import com.example.tradebot.data.entity.Trade;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class TradeDao implements ITradeDao {
    private final JdbcTemplate jdbcTemplate;

    public TradeDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Trade> getTradesByAccount(Long accountId) {
        String sql = "SELECT id, account_id, symbol, quantity, price, side, fee, executed_at " +
                "FROM trades WHERE account_id = ?";
        return jdbcTemplate.query(sql, (rs, rowNum) ->
                new Trade(
                        rs.getLong("id"),
                        rs.getLong("account_id"),
                        rs.getString("symbol"),
                        Trade.Side.valueOf(rs.getString("side").toUpperCase()),
                        rs.getBigDecimal("quantity"),
                        rs.getBigDecimal("price"),
                        rs.getBigDecimal("fee"),
                        rs.getTimestamp("executed_at").toLocalDateTime()
                ), accountId);
    }

    @Override
    public void saveTrade(Trade trade) {
        String sql = "INSERT INTO trades (account_id, symbol, side, quantity, price, fee, executed_at) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";
        jdbcTemplate.update(sql,
                trade.getAccountId(),
                trade.getSymbol(),
                trade.getSide().name(),
                trade.getQuantity(),
                trade.getPrice(),
                trade.getFee(),
                trade.getExecutedAt());
    }
}
