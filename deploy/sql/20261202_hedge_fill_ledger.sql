CREATE TABLE IF NOT EXISTS trade_hedge_fill (
    fill_id BIGINT NOT NULL PRIMARY KEY,
    position_id BIGINT NOT NULL,
    order_id BIGINT NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS trade_hedge_lot (
    fill_id BIGINT NOT NULL PRIMARY KEY,
    position_id BIGINT NOT NULL,
    open_side VARCHAR(4) NOT NULL,
    source_code VARCHAR(100),
    contract_size INT,
    lots DECIMAL(30,10) NOT NULL,
    closed_internal DECIMAL(30,10) NOT NULL DEFAULT 0,
    INDEX idx_hedge_position (position_id,open_side,fill_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS trade_hedge_allocation (
    lot_id BIGINT NOT NULL,
    close_fill_id BIGINT NOT NULL,
    close_order_id BIGINT NOT NULL,
    lots DECIMAL(30,10) NOT NULL,
    price DECIMAL(30,10) NOT NULL,
    PRIMARY KEY (lot_id,close_fill_id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS trade_hedge_leg (
    id BIGINT NOT NULL PRIMARY KEY,
    lot_id BIGINT NOT NULL,
    fill_id BIGINT NOT NULL,
    order_id BIGINT NOT NULL,
    opening TINYINT NOT NULL,
    symbol VARCHAR(64) NOT NULL,
    side VARCHAR(4) NOT NULL,
    source_code VARCHAR(100) NOT NULL,
    contract_size INT,
    price DECIMAL(30,10) NOT NULL,
    lots DECIMAL(30,10) NOT NULL,
    filled DECIMAL(30,10) NOT NULL DEFAULT 0,
    state TINYINT NOT NULL DEFAULT 0,
    lp_order_id VARCHAR(64),
    exec_price DECIMAL(30,10),
    raw_report TEXT,
    INDEX idx_hedge_ready (state,id),
    INDEX idx_hedge_lot (lot_id,opening,fill_id),
    INDEX idx_hedge_order (order_id)
) ENGINE=InnoDB;
