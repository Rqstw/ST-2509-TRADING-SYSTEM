package org.example.controller;

import org.example.entity.Asset;
import org.example.entity.PositionView;
import org.example.entity.Trade;
import org.example.repository.AssetRepository;
import org.example.repository.PortfolioRepository;
import org.example.repository.TradeRepository;
import org.example.repository.UserRepository;
import org.example.service.TradingService;

import java.math.BigDecimal;
import java.sql.Connection;
import java.util.List;

public class AppController {
    private final UserRepository userRepo;
    private final AssetRepository assetRepo;
    private final PortfolioRepository portfolioRepo;
    private final TradeRepository tradeRepo;

    private final TradingService tradingService;

    public AppController(UserRepository userRepo,
                         AssetRepository assetRepo,
                         PortfolioRepository portfolioRepo,
                         TradeRepository tradeRepo,
                         TradingService tradingService) {
        this.userRepo = userRepo;
        this.assetRepo = assetRepo;
        this.portfolioRepo = portfolioRepo;
        this.tradeRepo = tradeRepo;
        this.tradingService = tradingService;
    }

    // Login or auto-create user if not exists
    public long login(Connection conn, String username) throws Exception {
        return userRepo.findOrCreateUser(conn, username);
    }

    public BigDecimal balance(Connection conn, long userId) throws Exception {
        return userRepo.getBalance(conn, userId);
    }

    public void deposit(Connection conn, long userId, BigDecimal amount) throws Exception {
        userRepo.deposit(conn, userId, amount);
    }

    public List<Asset> assets(Connection conn) throws Exception {
        return assetRepo.findAll(conn);
    }

    public void buy(Connection conn, long userId, String symbol, BigDecimal qty) throws Exception {
        long assetId = assetRepo.findIdBySymbol(conn, symbol);
        tradingService.buy(conn, userId, assetId, qty);
    }

    public void sell(Connection conn, long userId, String symbol, BigDecimal qty) throws Exception {
        long assetId = assetRepo.findIdBySymbol(conn, symbol);
        tradingService.sell(conn, userId, assetId, qty);
    }

    public List<PositionView> portfolio(Connection conn, long userId) throws Exception {
        return portfolioRepo.getPortfolio(conn, userId);
    }

    public List<Trade> trades(Connection conn, long userId, int limit) throws Exception {
        return tradeRepo.getTrades(conn, userId, limit);
    }
}
