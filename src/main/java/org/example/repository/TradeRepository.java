package org.example.repository;

import org.example.entity.Trade;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TradeRepository {

    public void insertTrade(Connection conn, long userId, long assetId, String side,
                            BigDecimal qty, BigDecimal price, BigDecimal total) throws SQLException {
        String sql = """
            INSERT INTO trades(user_id, asset_id, side, quantity, price, total)
            VALUES (?, ?, ?, ?, ?, ?)
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setLong(2, assetId);
            ps.setString(3, side);
            ps.setBigDecimal(4, qty);
            ps.setBigDecimal(5, price);
            ps.setBigDecimal(6, total);
            ps.executeUpdate();
        }
    }

    public List<Trade> getTrades(Connection conn, long userId, int limit) throws SQLException {
        String sql = """
            SELECT id, user_id, asset_id, side, quantity, price, total, created_at
            FROM trades
            WHERE user_id = ?
            ORDER BY created_at DESC
            LIMIT ?
            """;
        List<Trade> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Timestamp ts = rs.getTimestamp("created_at");
                    LocalDateTime dt = ts.toLocalDateTime();
                    list.add(new Trade(
                            rs.getLong("id"),
                            rs.getLong("user_id"),
                            rs.getLong("asset_id"),
                            rs.getString("side"),
                            rs.getBigDecimal("quantity"),
                            rs.getBigDecimal("price"),
                            rs.getBigDecimal("total"),
                            dt
                    ));
                }
            }
        }
        return list;
    }
}
