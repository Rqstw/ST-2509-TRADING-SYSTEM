package org.example;

import org.example.config.db.Db;
import org.example.controller.AppController;
import org.example.repository.*;
import org.example.service.*;
import org.example.ui.ConsoleUI;
import org.example.config.db.Db;
import org.example.controller.AppController;
import org.example.repository.AssetRepository;
import org.example.repository.PortfolioRepository;
import org.example.repository.TradeRepository;
import org.example.repository.UserRepository;
import org.example.service.TradingService;
import org.example.ui.ConsoleUI;

import java.sql.Connection;

public class Main {
    public static void main(String[] args) {

        UserRepository userRepo = new UserRepository();
        AssetRepository assetRepo = new AssetRepository();
        PortfolioRepository portfolioRepo = new PortfolioRepository();
        TradeRepository tradeRepo = new TradeRepository();

        TradingService tradingService =
                new TradingService(userRepo, assetRepo, portfolioRepo, tradeRepo);

        AppController controller = new AppController(
                userRepo,
                assetRepo,
                portfolioRepo,
                tradeRepo,
                tradingService
        );

        try (Connection conn = Db.getConnection()) {
            new ConsoleUI(controller).start(conn);
        } catch (Exception e) {
            System.out.println("Cannot start app: " + e.getMessage());
        }
    }
}

