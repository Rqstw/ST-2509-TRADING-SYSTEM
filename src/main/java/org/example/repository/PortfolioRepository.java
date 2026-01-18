package org.example.repository;

import org.example.entity.PositionView;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PortfolioRepository {

    public void addQuantity(Connection conn, long userId, long assetId, BigDecimal qty) throws SQLException {
        if (qty == null || qty.signum() <= 0) throw new IllegalArgumentException("Quantity must be > 0");

        String sql = """
            INSERT INTO portfolio_positions(user_id, asset_id, quantity)
            VALUES (?, ?, ?)
            ON CONFLICT (user_id, asset_id)
            DO UPDATE SET quantity = portfolio_positions.quantity + EXCLUDED.quantity
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            ps.setLong(2, assetId);
            ps.setBigDecimal(3, qty);
            ps.executeUpdate();
        }
    }

    public void subtractQuantity(Connection conn, long userId, long assetId, BigDecimal qty) throws SQLException {
        if (qty == null || qty.signum() <= 0) throw new IllegalArgumentException("Quantity must be > 0");

        String sql = """
            UPDATE portfolio_positions
            SET quantity = quantity - ?
            WHERE user_id = ? AND asset_id = ? AND quantity >= ?
            """;
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBigDecimal(1, qty);
            ps.setLong(2, userId);
            ps.setLong(3, assetId);
            ps.setBigDecimal(4, qty);
            int updated = ps.executeUpdate();
            if (updated != 1) throw new IllegalArgumentException("Not enough asset quantity to sell.");
        }

        String cleanup = "DELETE FROM portfolio_positions WHERE user_id=? AND asset_id=? AND quantity = 0";
        try (PreparedStatement ps = conn.prepareStatement(cleanup)) {
            ps.setLong(1, userId);
            ps.setLong(2, assetId);
            ps.executeUpdate();
        }
    }

    public List<PositionView> getPortfolio(Connection conn, long userId) throws SQLException {
        String sql = """
            SELECT a.symbol, p.quantity
            FROM portfolio_positions p
            JOIN assets a ON a.id = p.asset_id
            WHERE p.user_id = ?
            ORDER BY a.symbol
            """;
        List<PositionView> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new PositionView(rs.getString("symbol"), rs.getBigDecimal("quantity")));
                }
            }
        }
        return list;
    }
}
