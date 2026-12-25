-- Idempotent MySQL 8.0 sync triggers for trade-agent within the active database (no hardcoded env schema names).
-- Fixes:
-- 1. BUY -> 1, SELL -> 2 (aligned with TradeDirectionEnum.BUY(1), SELL(2)).
-- 2. Only syncs real customer DEPOSIT ('10') and WITHDRAWAL ('20') into agent_fund_records;
--    excludes AGENT_COMMISSION ('120') so agent commission withdrawals never pollute deposit stats.
-- 3. Uses INSERT ... ON DUPLICATE KEY UPDATE to stay idempotent on retries/updates.

DROP TRIGGER IF EXISTS `after_trade_records_insert`;
DROP TRIGGER IF EXISTS `after_trade_records_update`;
DROP TRIGGER IF EXISTS `trade_money_records_after_insert`;
DROP TRIGGER IF EXISTS `trade_symbol_group_after_insert`;
DROP TRIGGER IF EXISTS `trade_symbol_group_after_update`;
DROP TRIGGER IF EXISTS `trade_symbols_after_insert`;
DROP TRIGGER IF EXISTS `trade_symbols_after_update`;
DROP TRIGGER IF EXISTS `trade_account_group_after_insert`;
DROP TRIGGER IF EXISTS `trade_account_group_after_update`;
DROP TRIGGER IF EXISTS `trade_account_after_insert`;
DROP TRIGGER IF EXISTS `trade_account_after_update`;

DELIMITER $$

CREATE TRIGGER `after_trade_records_insert` AFTER INSERT ON `trade_records` FOR EACH ROW
BEGIN
    DECLARE v_open_time TIMESTAMP;
    DECLARE v_is_simulate INT DEFAULT 1;
    DECLARE v_group_name VARCHAR(128);

    SELECT tbo.create_time, tag.is_simulate, tag.group_name
    INTO v_open_time, v_is_simulate, v_group_name
    FROM trade_account ta
    INNER JOIN trade_account_group tag ON ta.account_group_id = tag.id
    INNER JOIN trade_bag_order tbo ON tbo.id = NEW.bag_order_id
    WHERE ta.id = NEW.trade_account_id
    LIMIT 1;

    IF NEW.in_out = '20' AND v_is_simulate = 0 THEN
        INSERT INTO agent_trade_records (
            id, user_id, trade_account_id, trade_direction, trade_volume,
            realized_profit_loss, order_no, symbol, open_time, create_time,
            handling_fees, trade_group_name
        )
        VALUES (
            NEW.id, NEW.user_id, NEW.trade_account_id,
            CASE
                WHEN NEW.buy_sell IN ('10', 'BUY', 'buy') THEN 1
                WHEN NEW.buy_sell IN ('20', 'SELL', 'sell') THEN 2
                ELSE 0
            END,
            NEW.trading_volume,
            COALESCE(NEW.profit, 0.000000),
            CAST(NEW.id AS CHAR),
            NEW.symbol,
            v_open_time,
            NEW.create_time,
            COALESCE(NEW.handling_fees, 0.000000),
            v_group_name
        )
        ON DUPLICATE KEY UPDATE
            trade_volume = VALUES(trade_volume),
            realized_profit_loss = VALUES(realized_profit_loss),
            handling_fees = VALUES(handling_fees);
    END IF;
END$$

CREATE TRIGGER `trade_money_records_after_insert` AFTER INSERT ON `trade_money_records` FOR EACH ROW
BEGIN
    DECLARE v_is_simulate INT DEFAULT 1;
    SELECT tag.is_simulate INTO v_is_simulate
    FROM trade_account ta
    INNER JOIN trade_account_group tag ON ta.account_group_id = tag.id
    WHERE ta.id = NEW.account_id
    LIMIT 1;

    -- Strictly only sync real customer DEPOSIT ('10') and WITHDRAWAL ('20').
    -- AGENT_COMMISSION ('120') is excluded to prevent deposit/net-deposit inflation.
    IF v_is_simulate = 0 AND NEW.type IN ('10', '20') THEN
        INSERT INTO agent_fund_records (
            id, user_id, transaction_type, trade_account_id, amount, receipt_time, remark, create_time
        )
        VALUES (
            NEW.id,
            NEW.user_id,
            CASE WHEN NEW.type = '10' THEN 0 ELSE 1 END,
            NEW.account_id,
            ABS(COALESCE(NEW.money, 0.000000)),
            NEW.create_time,
            NEW.remark,
            COALESCE(NEW.create_time, NOW())
        )
        ON DUPLICATE KEY UPDATE amount = VALUES(amount);
    END IF;
END$$

CREATE TRIGGER `trade_symbol_group_after_insert` AFTER INSERT ON `trade_symbol_group` FOR EACH ROW
BEGIN
    INSERT INTO agent_trade_symbol_group (id, parent_id, group_name, remark)
    VALUES (NEW.id, NEW.parent_id, NEW.group_name, NEW.remark)
    ON DUPLICATE KEY UPDATE parent_id = VALUES(parent_id), group_name = VALUES(group_name), remark = VALUES(remark);
END$$

CREATE TRIGGER `trade_symbol_group_after_update` AFTER UPDATE ON `trade_symbol_group` FOR EACH ROW
BEGIN
    UPDATE agent_trade_symbol_group
    SET parent_id = NEW.parent_id, group_name = NEW.group_name, remark = NEW.remark
    WHERE id = NEW.id;
END$$

CREATE TRIGGER `trade_symbols_after_insert` AFTER INSERT ON `trade_symbols` FOR EACH ROW
BEGIN
    INSERT INTO agent_trade_symbols (id, symbol, alias, symbol_group_id, symbol_decimal, classify, img_url, status, remark, is_deleted)
    VALUES (NEW.id, NEW.symbol, NEW.alias, NEW.symbol_group_id, NEW.symbol_decimal, NEW.classify, NEW.img_url, NEW.status, NEW.remark, NEW.is_deleted)
    ON DUPLICATE KEY UPDATE symbol = VALUES(symbol), alias = VALUES(alias), symbol_group_id = VALUES(symbol_group_id),
        symbol_decimal = VALUES(symbol_decimal), classify = VALUES(classify), img_url = VALUES(img_url),
        status = VALUES(status), remark = VALUES(remark), is_deleted = VALUES(is_deleted);
END$$

CREATE TRIGGER `trade_symbols_after_update` AFTER UPDATE ON `trade_symbols` FOR EACH ROW
BEGIN
    UPDATE agent_trade_symbols
    SET symbol = NEW.symbol, alias = NEW.alias, symbol_group_id = NEW.symbol_group_id,
        symbol_decimal = NEW.symbol_decimal, classify = NEW.classify, img_url = NEW.img_url,
        status = NEW.status, remark = NEW.remark, is_deleted = NEW.is_deleted
    WHERE id = NEW.id;
END$$

CREATE TRIGGER `trade_account_group_after_insert` AFTER INSERT ON `trade_account_group` FOR EACH ROW
BEGIN
    INSERT INTO agent_account_group (id, group_code, group_name, remark, is_simulate, is_deleted)
    VALUES (NEW.id, NEW.group_code, NEW.group_name, NEW.remark, COALESCE(NEW.is_simulate, 0), COALESCE(NEW.is_deleted, 0))
    ON DUPLICATE KEY UPDATE group_code = VALUES(group_code), group_name = VALUES(group_name),
        remark = VALUES(remark), is_simulate = VALUES(is_simulate), is_deleted = VALUES(is_deleted);
END$$

CREATE TRIGGER `trade_account_group_after_update` AFTER UPDATE ON `trade_account_group` FOR EACH ROW
BEGIN
    UPDATE agent_account_group
    SET group_code = NEW.group_code, group_name = NEW.group_name, remark = NEW.remark,
        is_simulate = COALESCE(NEW.is_simulate, 0), is_deleted = COALESCE(NEW.is_deleted, 0)
    WHERE id = NEW.id;
END$$

CREATE TRIGGER `trade_account_after_insert` AFTER INSERT ON `trade_account` FOR EACH ROW
BEGIN
    INSERT INTO agent_trade_account (id, user_id, account_group_id, name, money, currency_unit, status, remark, create_time, is_deleted)
    VALUES (NEW.id, NEW.client_id, NEW.account_group_id, NEW.name, NEW.money, NEW.currency_unit, NEW.status, NEW.remark, NEW.create_time, COALESCE(NEW.is_deleted, 0))
    ON DUPLICATE KEY UPDATE account_group_id = VALUES(account_group_id), name = VALUES(name),
        money = VALUES(money), currency_unit = VALUES(currency_unit), status = VALUES(status),
        remark = VALUES(remark), is_deleted = VALUES(is_deleted);
END$$

CREATE TRIGGER `trade_account_after_update` AFTER UPDATE ON `trade_account` FOR EACH ROW
BEGIN
    UPDATE agent_trade_account
    SET account_group_id = NEW.account_group_id, name = NEW.name, money = NEW.money,
        currency_unit = NEW.currency_unit, status = NEW.status, remark = NEW.remark,
        is_deleted = COALESCE(NEW.is_deleted, 0)
    WHERE id = NEW.id;
END$$

DELIMITER ;
