package org.example.repository;

import org.example.entity.Asset;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AssetRepository {

    public List<Asset> findAll(Connection conn) throws SQLException {
        String sql = "SELECT id, symbol, name, price FROM assets ORDER BY symbol";
        List<Asset> list = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Asset(
                        rs.getLong("id"),
                        rs.getString("symbol"),
                        rs.getString("name"),
                        rs.getBigDecimal("price")
                ));
            }
        }
        return list;
    }

    public BigDecimal getPrice(Connection conn, long assetId) throws SQLException {
        String sql = "SELECT price FROM assets WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, assetId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getBigDecimal("price");
                throw new IllegalArgumentException("Asset not found id=" + assetId);
            }
        }
    }

    public long findIdBySymbol(Connection conn, String symbol) throws SQLException {
        String sql = "SELECT id FROM assets WHERE symbol = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, symbol);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getLong("id");
                throw new IllegalArgumentException("Asset not found symbol=" + symbol);
            }
        }
    }
}
