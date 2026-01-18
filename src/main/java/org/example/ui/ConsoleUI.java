package org.example.ui;

import org.example.controller.AppController;
import org.example.entity.*;

import java.math.BigDecimal;
import java.sql.Connection;
import java.util.List;
import java.util.Scanner;

public class ConsoleUI {
    private final AppController controller;

    public ConsoleUI(AppController controller) {
        this.controller = controller;
    }

    public void start(Connection conn) {
        Scanner sc = new Scanner(System.in);

        try {
            printBanner();
            System.out.print("Enter username (seed: Ayo6767): ");
            String username = sc.nextLine().trim();
            long userId = controller.login(conn, username);

            while (true) {
                printMenu();
                System.out.print("Choose: ");
                String choice = sc.nextLine().trim();

                try {
                    switch (choice) {
                        case "1" -> showAssets(conn);
                        case "2" -> System.out.println("Balance: " + controller.balance(conn, userId));
                        case "3" -> deposit(conn, sc, userId);
                        case "4" -> buy(conn, sc, userId);
                        case "5" -> sell(conn, sc, userId);
                        case "6" -> showPortfolio(conn, userId);
                        case "7" -> showTrades(conn, userId);
                        case "0" -> {
                            System.out.println("Bye!");
                            return;
                        }
                        default -> System.out.println("Unknown option.");
                    }
                } catch (Exception e) {
                    System.out.println("Error: " + e.getMessage());
                }
            }
        } catch (Exception e) {
            System.out.println("Fatal error: " + e.getMessage());
        }
    }

    // ===================== UI ACTIONS =====================

    private void showAssets(Connection conn) throws Exception {
        List<Asset> assets = controller.assets(conn);
        System.out.println("\nAssets:");
        if (assets.isEmpty()) {
            System.out.println("(empty)");
            return;
        }
        System.out.println("SYMBOL | NAME     | PRICE");
        System.out.println("--------------------------");
        for (Asset a : assets) {
            System.out.println(a.symbol() + " | " + a.name() + " | " + a.price());
        }
        System.out.println();
    }

    private void deposit(Connection conn, Scanner sc, long userId) throws Exception {
        System.out.print("Amount: ");
        BigDecimal amount = readMoney(sc);
        controller.deposit(conn, userId, amount);
        System.out.println("Deposited. Balance: " + controller.balance(conn, userId));
    }

    private void buy(Connection conn, Scanner sc, long userId) throws Exception {
        System.out.print("Asset symbol (BTC/ETH/AAPL): ");
        String sym = sc.nextLine().trim().toUpperCase();
        System.out.print("Quantity: ");
        BigDecimal qty = readQty(sc);

        controller.buy(conn, userId, sym, qty);
        System.out.println("BUY done. Balance: " + controller.balance(conn, userId));
    }

    private void sell(Connection conn, Scanner sc, long userId) throws Exception {
        System.out.print("Asset symbol (BTC/ETH/AAPL): ");
        String sym = sc.nextLine().trim().toUpperCase();
        System.out.print("Quantity: ");
        BigDecimal qty = readQty(sc);

        controller.sell(conn, userId, sym, qty);
        System.out.println("SELL done. Balance: " + controller.balance(conn, userId));
    }

    private void showPortfolio(Connection conn, long userId) throws Exception {
        List<PositionView> pf = controller.portfolio(conn, userId);
        System.out.println("\nPortfolio:");
        if (pf.isEmpty()) {
            System.out.println("(empty)\n");
            return;
        }
        System.out.println("SYMBOL | QTY");
        System.out.println("------------");
        for (PositionView p : pf) {
            System.out.println(p.symbol() + " | " + p.quantity());
        }
        System.out.println();
    }

    private void showTrades(Connection conn, long userId) throws Exception {
        List<Trade> trades = controller.trades(conn, userId, 20);
        System.out.println("\nLast trades:");
        if (trades.isEmpty()) {
            System.out.println("(no trades)\n");
            return;
        }
        for (Trade t : trades) {
            System.out.println("#" + t.id() + " " + t.createdAt() + " " + t.side()
                    + " assetId=" + t.assetId()
                    + " qty=" + t.quantity()
                    + " price=" + t.price()
                    + " total=" + t.total());
        }
        System.out.println();
    }

    // ===================== INPUT HELPERS =====================

    private BigDecimal readMoney(Scanner sc) {
        String s = sc.nextLine().trim();
        BigDecimal val = new BigDecimal(s);
        if (val.scale() > 2) throw new IllegalArgumentException("Money must have max 2 decimals.");
        if (val.signum() <= 0) throw new IllegalArgumentException("Amount must be > 0.");
        return val;
    }

    private BigDecimal readQty(Scanner sc) {
        String s = sc.nextLine().trim();
        BigDecimal val = new BigDecimal(s);
        if (val.signum() <= 0) throw new IllegalArgumentException("Quantity must be > 0.");
        return val;
    }

    // ===================== ASCII ART =====================

    private void printBanner() {
        System.out.println("""
                ==================================================
                      TRADING SYSTEM  |  Console + PostgreSQL
                ==================================================
                   Assets  |  Portfolio  |  Trades  |  Balance
                ==================================================
                """);
    }

    private void printMenu() {
        System.out.println("""
                ┌───────────────────────────────────────────────┐
                │                 TRADING  MENU                 │
                ├───────────────────────────────────────────────┤
                │ 1) Show assets                                │
                │ 2) Show balance                               │
                │ 3) Deposit                                    │
                │ 4) Buy                                        │
                │ 5) Sell                                       │
                │ 6) Show portfolio                             │
                │ 7) Show trades history                        │
                │ 0) Exit                                       │
                └───────────────────────────────────────────────┘
                """);
    }
}

