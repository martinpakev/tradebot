package com.example.tradebot.dao.implementation;

import com.example.tradebot.dao.Interfaces.IPositionDao;
import com.example.tradebot.data.entity.Position;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.List;

@Repository
public class PositionDao implements IPositionDao {

    private final JdbcTemplate jdbcTemplate;

    public PositionDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Position getPositionById(Long positionId){
        String sql = "SELECT id, account_id, symbol, quantity, avg_price, updated_at FROM positions WHERE id = ?";
        return jdbcTemplate.queryForObject(sql, (rs, rowNum) -> new Position(
                rs.getLong("id"),
                rs.getLong("account_id"),
                rs.getString("symbol"),
                rs.getBigDecimal("quantity"),
                rs.getBigDecimal("avg_price"),
                rs.getTimestamp("updated_at").toLocalDateTime()
        ), positionId);
    }

    @Override
    public List<Position> getPositionsByAccount(Long accountId) {
        String sql = "SELECT id, account_id, symbol, quantity, avg_price, updated_at " +
                "FROM positions WHERE account_id = ?";
        return jdbcTemplate.query(sql, (rs, rowNum) -> new Position(
                rs.getLong("id"),
                rs.getLong("account_id"),
                rs.getString("symbol"),
                rs.getBigDecimal("quantity"),
                rs.getBigDecimal("avg_price"),
                rs.getTimestamp("updated_at").toLocalDateTime()
        ), accountId);
    }

    @Override
    public void saveOrUpdatePosition(Position position) {
        // Ако вече има позиция за този symbol и account, обновява quantity и avgPrice
        String sql = "INSERT INTO positions (account_id, symbol, quantity, avg_price, updated_at) " +
                "VALUES (?, ?, ?, ?, ?) " +
                "ON DUPLICATE KEY UPDATE quantity = ?, avg_price = ?, updated_at = ?";
        jdbcTemplate.update(sql,
                position.getAccountId(),
                position.getSymbol(),
                position.getQuantity(),
                position.getAvgPrice(),
                Timestamp.valueOf(position.getUpdatedAt()),
                position.getQuantity(),
                position.getAvgPrice(),
                Timestamp.valueOf(position.getUpdatedAt())
        );
    }

    @Override
    public Position findByAccountIdAndSymbol(Long accountId, String symbol) {
        String sql = "SELECT id, account_id, symbol, quantity, avg_price, updated_at " +
                "FROM positions WHERE account_id = ? AND symbol = ?";

        try {
            return jdbcTemplate.queryForObject(sql,
                    (rs, rowNum) -> new Position(
                            rs.getLong("id"),
                            rs.getLong("account_id"),
                            rs.getString("symbol"),
                            rs.getBigDecimal("quantity"),
                            rs.getBigDecimal("avg_price"),
                            rs.getTimestamp("updated_at") != null
                                    ? rs.getTimestamp("updated_at").toLocalDateTime()
                                    : null
                    ),
                    accountId, symbol
            );
        } catch (EmptyResultDataAccessException e) {
            return null;
        }
    }


}
