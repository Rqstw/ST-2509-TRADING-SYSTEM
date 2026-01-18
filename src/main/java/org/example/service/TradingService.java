package org.example.service;

import org.example.repository.*;

import java.math.BigDecimal;
import java.sql.Connection;

public class TradingService {
    private final UserRepository userRepo;
    private final AssetRepository assetRepo;
    private final PortfolioRepository portfolioRepo;
    private final TradeRepository tradeRepo;

    public TradingService(UserRepository userRepo, AssetRepository assetRepo,
                          PortfolioRepository portfolioRepo, TradeRepository tradeRepo) {
        this.userRepo = userRepo;
        this.assetRepo = assetRepo;
        this.portfolioRepo = portfolioRepo;
        this.tradeRepo = tradeRepo;
    }

    public void buy(Connection conn, long userId, long assetId, BigDecimal qty) throws Exception {
        if (qty == null || qty.signum() <= 0) throw new IllegalArgumentException("Quantity must be > 0");

        conn.setAutoCommit(false);
        try {
            BigDecimal price = assetRepo.getPrice(conn, assetId);
            BigDecimal total = price.multiply(qty);

            BigDecimal balance = userRepo.getBalance(conn, userId);
            if (balance.compareTo(total) < 0) throw new IllegalArgumentException("Not enough balance.");

            userRepo.updateBalance(conn, userId, balance.subtract(total));
            portfolioRepo.addQuantity(conn, userId, assetId, qty);
            tradeRepo.insertTrade(conn, userId, assetId, "BUY", qty, price, total);

            conn.commit();
        } catch (Exception e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }

    public void sell(Connection conn, long userId, long assetId, BigDecimal qty) throws Exception {
        if (qty == null || qty.signum() <= 0) throw new IllegalArgumentException("Quantity must be > 0");

        conn.setAutoCommit(false);
        try {
            BigDecimal price = assetRepo.getPrice(conn, assetId);
            BigDecimal total = price.multiply(qty);

            portfolioRepo.subtractQuantity(conn, userId, assetId, qty);

            BigDecimal balance = userRepo.getBalance(conn, userId);
            userRepo.updateBalance(conn, userId, balance.add(total));

            tradeRepo.insertTrade(conn, userId, assetId, "SELL", qty, price, total);

            conn.commit();
        } catch (Exception e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }
}
