package org.example.repository;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserRepository {

    // Old method (can keep it, but UI/controller should use findOrCreateUser)
    public long findUserIdByUsername(Connection conn, String username) throws SQLException {
        String sql = "SELECT id FROM users WHERE username = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getLong("id");
                throw new IllegalArgumentException("User not found: " + username);
            }
        }
    }

    // NEW: login or create user if not exists
    public long findOrCreateUser(Connection conn, String username) throws SQLException {
        String u = username == null ? "" : username.trim();
        if (u.isEmpty()) throw new IllegalArgumentException("Username cannot be empty");

        // 1) Try find existing user
        String select = "SELECT id FROM users WHERE username = ?";
        try (PreparedStatement ps = conn.prepareStatement(select)) {
            ps.setString(1, u);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getLong("id");
            }
        }

        // 2) If not found -> create new user and return id
        String insert = "INSERT INTO users(username) VALUES (?) RETURNING id";
        try (PreparedStatement ps = conn.prepareStatement(insert)) {
            ps.setString(1, u);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getLong("id");
            }
        }
    }

    public BigDecimal getBalance(Connection conn, long userId) throws SQLException {
        String sql = "SELECT balance FROM users WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getBigDecimal("balance");
                throw new IllegalArgumentException("User not found by id: " + userId);
            }
        }
    }

    public void updateBalance(Connection conn, long userId, BigDecimal newBalance) throws SQLException {
        String sql = "UPDATE users SET balance = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBigDecimal(1, newBalance);
            ps.setLong(2, userId);
            if (ps.executeUpdate() != 1) throw new SQLException("Balance update failed for userId=" + userId);
        }
    }

    public void deposit(Connection conn, long userId, BigDecimal amount) throws SQLException {
        if (amount == null || amount.signum() <= 0) throw new IllegalArgumentException("Deposit must be > 0");
        String sql = "UPDATE users SET balance = balance + ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBigDecimal(1, amount);
            ps.setLong(2, userId);
            if (ps.executeUpdate() != 1) throw new SQLException("Deposit failed.");
        }
    }
}

