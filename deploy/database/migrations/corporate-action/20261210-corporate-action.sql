CREATE TABLE IF NOT EXISTS trade_corporate_action_event (
    id BIGINT NOT NULL PRIMARY KEY,
    event_type VARCHAR(32) NOT NULL DEFAULT 'CASH_DIVIDEND',
    event_name VARCHAR(128) NOT NULL,
    server_name VARCHAR(32) NOT NULL DEFAULT 'VTS',
    symbol_type VARCHAR(32) NOT NULL,
    symbol VARCHAR(64) NOT NULL,
    calc_template VARCHAR(32) NOT NULL DEFAULT 'PER_SHARE',
    ex_dividend_date DATE NOT NULL,
    position_cutoff_time DATETIME NOT NULL,
    dividend_currency VARCHAR(32) NOT NULL DEFAULT 'USD',
    account_currency VARCHAR(32) NOT NULL DEFAULT 'USD',
    currency_precision INT NOT NULL DEFAULT 2,
    exchange_rate DECIMAL(24,8) NOT NULL DEFAULT 1.00000000,
    dividend_amount DECIMAL(24,8) NOT NULL,
    long_tax_rate DECIMAL(10,4) NOT NULL DEFAULT 0.0000,
    status VARCHAR(32) NOT NULL DEFAULT 'DRAFT',
    snapshot_count INT NOT NULL DEFAULT 0,
    snapshot_time DATETIME NULL,
    review_remark VARCHAR(512) NULL,
    reviewed_by VARCHAR(64) NULL,
    reviewed_at DATETIME NULL,
    create_user VARCHAR(64) NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    is_deleted TINYINT NOT NULL DEFAULT 0,
    KEY idx_ca_event_status (status, is_deleted),
    KEY idx_ca_event_symbol (symbol, ex_dividend_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='公司行动事件表';

CREATE TABLE IF NOT EXISTS trade_corporate_action_adjustment (
    id BIGINT NOT NULL PRIMARY KEY,
    event_id BIGINT NOT NULL,
    event_name VARCHAR(128) NOT NULL,
    client_id BIGINT NULL,
    user_account VARCHAR(64) NULL,
    trade_account_id BIGINT NOT NULL,
    account_group_id BIGINT NULL,
    server_name VARCHAR(32) NOT NULL DEFAULT 'VTS',
    position_id BIGINT NOT NULL,
    symbol VARCHAR(64) NOT NULL,
    buy_sell VARCHAR(16) NOT NULL,
    order_volume DECIMAL(24,8) NOT NULL,
    contract_size DECIMAL(24,8) NOT NULL DEFAULT 1.00000000,
    dividend_amount DECIMAL(24,8) NOT NULL,
    tax_rate DECIMAL(10,4) NOT NULL DEFAULT 0.0000,
    dividend_currency VARCHAR(32) NOT NULL,
    account_currency VARCHAR(32) NOT NULL,
    exchange_rate DECIMAL(24,8) NOT NULL,
    gross_amount DECIMAL(24,8) NOT NULL,
    tax_amount DECIMAL(24,8) NOT NULL,
    adjustment_amount DECIMAL(24,8) NOT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'PENDING',
    money_record_order_no VARCHAR(128) NULL,
    error_message VARCHAR(512) NULL,
    executed_by VARCHAR(64) NULL,
    executed_at DATETIME NULL,
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_ca_event_pos (event_id, position_id),
    KEY idx_ca_adj_account (trade_account_id),
    KEY idx_ca_adj_status (status, create_time),
    KEY idx_ca_adj_symbol (symbol)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='公司行动现金调整明细表';

INSERT INTO blade_menu (id, parent_id, code, name, alias, path, sort, category, is_open, is_deleted)
VALUES (202612100060010001, 0, 'corporate-action', '公司行动', 'corporate-action', '/corporate-action', 15, 1, 1, 0)
ON DUPLICATE KEY UPDATE name='公司行动', alias='corporate-action', path='/corporate-action', is_deleted=0;

INSERT INTO blade_role_menu (id, role_id, menu_id)
SELECT 202612100060010002, r.id, m.id
FROM blade_role r
JOIN blade_menu m ON m.code = 'corporate-action'
WHERE r.id = 1123598816738675201 AND r.role_alias = 'administrator' AND r.is_deleted = 0 AND m.is_deleted = 0
ON DUPLICATE KEY UPDATE id = 202612100060010002;
