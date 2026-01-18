	-- 1) USERS
-- Stores application users and their cash balance
CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    balance NUMERIC(18,2) NOT NULL DEFAULT 0 CHECK (balance >= 0)
);

COMMENT ON TABLE users IS 'Application users with cash balance';
COMMENT ON COLUMN users.username IS 'Unique login name';
COMMENT ON COLUMN users.balance IS 'Cash balance, non-negative';

-- 2) ASSETS
-- Stores tradable assets (symbols) and their current price
CREATE TABLE IF NOT EXISTS assets (
    id BIGSERIAL PRIMARY KEY,
    symbol VARCHAR(10) UNIQUE NOT NULL,
    name VARCHAR(100) NOT NULL,
    price NUMERIC(18,2) NOT NULL CHECK (price >= 0)
);

COMMENT ON TABLE assets IS 'Tradable assets with a price';
COMMENT ON COLUMN assets.symbol IS 'Unique ticker symbol (e.g., BTC, ETH, AAPL)';
COMMENT ON COLUMN assets.price IS 'Current price, non-negative';

-- 3) PORTFOLIO POSITIONS
-- Stores how much of each asset each user owns
CREATE TABLE IF NOT EXISTS portfolio_positions (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    asset_id BIGINT NOT NULL REFERENCES assets(id) ON DELETE CASCADE,
    quantity NUMERIC(18,6) NOT NULL CHECK (quantity >= 0),
    UNIQUE(user_id, asset_id)
);

COMMENT ON TABLE portfolio_positions IS 'User holdings per asset (portfolio)';
COMMENT ON COLUMN portfolio_positions.quantity IS 'Owned quantity (can be fractional), non-negative';

-- 4) TRADES
-- Stores history of completed buy/sell operations
CREATE TABLE IF NOT EXISTS trades (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id),
    asset_id BIGINT NOT NULL REFERENCES assets(id),
    side VARCHAR(4) NOT NULL CHECK (side IN ('BUY','SELL')),
    quantity NUMERIC(18,6) NOT NULL CHECK (quantity > 0),
    price NUMERIC(18,2) NOT NULL CHECK (price >= 0),
    total NUMERIC(18,2) NOT NULL CHECK (total >= 0),
    created_at TIMESTAMP NOT NULL DEFAULT NOW()
);

COMMENT ON TABLE trades IS 'Trade history (completed BUY/SELL operations)';
COMMENT ON COLUMN trades.side IS 'Trade side: BUY or SELL';
COMMENT ON COLUMN trades.total IS 'Computed total = quantity * price';

-- Helpful indexes for faster queries (optional but good practice)
CREATE INDEX IF NOT EXISTS idx_trades_user_created ON trades(user_id, created_at DESC);
CREATE INDEX IF NOT EXISTS idx_positions_user ON portfolio_positions(user_id);



-- Seed user (can be used at login screen)
INSERT INTO users(username, balance)
VALUES ('Ayo6767', 100000)
ON CONFLICT (username) DO NOTHING;

-- Seed assets
INSERT INTO assets(symbol, name, price) VALUES
('BTC', 'Bitcoin', 25000000),
('ETH', 'Ethereum', 1500000),
('AAPL', 'Apple', 90000)
ON CONFLICT (symbol) DO NOTHING;
