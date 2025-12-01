-- 行情源品种去除、报价货币必填约束【20250114】
ALTER TABLE market_symbol MODIFY COLUMN base_currency varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '基础货币';
ALTER TABLE market_symbol MODIFY COLUMN quote_currency varchar(32) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL COMMENT '报价货币';
