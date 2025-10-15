package com.example.tradebot.dao.implementation;

import com.example.tradebot.dao.Interfaces.IAccountDao;
import com.example.tradebot.data.entity.Account;
import com.example.tradebot.data.entity.Position;
import com.example.tradebot.data.entity.Trade;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class AccountDao implements IAccountDao {

    private final JdbcTemplate jdbcTemplate;

    public AccountDao(JdbcTemplate jdbcTemplate){
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Account getAccountById(Long accountId) {
        String sql = "SELECT id, user_id, mode, currency, balance, reserved FROM accounts WHERE id = ?";
        return jdbcTemplate.queryForObject(sql, (rs, rowNum) ->
                new Account(
                        rs.getLong("id"),
                        rs.getLong("user_id"),
                        Account.Mode.valueOf(rs.getString("mode")),
                        rs.getString("currency"),
                        rs.getBigDecimal("balance"),
                        rs.getBigDecimal("reserved")
                ), accountId);
    }

    @Override
    public List<Account> getAccountsByUserId(Long userId) {
        String sql = "SELECT id, user_id, mode, currency, balance, reserved FROM accounts WHERE user_id = ?";
        return jdbcTemplate.query(sql, (rs, rowNum) ->
                new Account(
                        rs.getLong("id"),
                        rs.getLong("user_id"),
                        Account.Mode.valueOf(rs.getString("mode")),
                        rs.getString("currency"),
                        rs.getBigDecimal("balance"),
                        rs.getBigDecimal("reserved")
                ), userId);
    }

    @Override
    public Account saveOrUpdateAccount(Account account) {
        if (account.getId() == null) {
            // INSERT
            String sql = "INSERT INTO accounts (user_id, mode, currency, balance, reserved) VALUES (?, ?, ?, ?, ?)";
            jdbcTemplate.update(sql,
                    account.getUserId(),
                    account.getMode().name(),
                    account.getCurrency(),
                    account.getBalance(),
                    account.getReserved()
            );
            Long id = jdbcTemplate.queryForObject("SELECT LAST_INSERT_ID()", Long.class);
            account.setId(id);
        } else {
            // UPDATE
            String sql = "UPDATE accounts SET mode = ?, currency = ?, balance = ?, reserved = ? WHERE id = ?";
            jdbcTemplate.update(sql,
                    account.getMode().name(),
                    account.getCurrency(),
                    account.getBalance(),
                    account.getReserved(),
                    account.getId()
            );
        }
        return account;
    }

    @Override
    public List<Position> getPositionsByAccount(Long accountId) {
        String sql = "SELECT id, account_id, symbol, quantity, avg_price, updated_at FROM positions WHERE account_id = ?";
        return jdbcTemplate.query(sql, (rs, rowNum) ->
                new Position(
                        rs.getLong("id"),
                        rs.getLong("account_id"),
                        rs.getString("symbol"),
                        rs.getBigDecimal("quantity"),
                        rs.getBigDecimal("avg_price"),
                        rs.getTimestamp("updated_at").toLocalDateTime()
                ), accountId);
    }

    @Override
    public List<Trade> getTradesByAccount(Long accountId) {
        String sql = "SELECT id, account_id, symbol, quantity, price, side, fee, executed_at FROM trades WHERE account_id = ?";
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
    public void deleteAccount(Long accountId) {
//        String deleteTrades = "DELETE FROM trades WHERE account_id = ?";
//        jdbcTemplate.update(deleteTrades, accountId);
//
//        String deletePositions = "DELETE FROM positions WHERE account_id = ?";
//        jdbcTemplate.update(deletePositions, accountId);

        String deleteAccount = "DELETE FROM accounts WHERE id = ?";
        jdbcTemplate.update(deleteAccount, accountId);
    }
}
