-- 仅调整已接入Vantage的黄金报价过滤，不修改合约、点差加点、订单或资金数据。
-- 当前黄金平台最小价格单位为0.001美元：普通200点=0.20美元，丢弃500点=0.50美元。
-- filterNum=1表示先过滤1条超过普通阈值的报价，下一条仍越界时放行，优先保证连续性。
-- 丢弃恢复要求同源至少5条报价、持续至少2秒，恢复点差不超过300点（0.30美元）。
-- 基础配置和现有四个账户组的黄金专属配置一起更新，避免组配置覆盖基础配置。
START TRANSACTION;
SET @vantage_gold_enabled = EXISTS (
  SELECT 1 FROM market_datasource WHERE code='mt51' AND ds_type='mt5'
  AND name LIKE '%Vantage%' AND status='1' AND is_deleted=0
);
CREATE TEMPORARY TABLE gold_quote_filter_conf_ids (id BIGINT PRIMARY KEY);
INSERT IGNORE INTO gold_quote_filter_conf_ids
SELECT symbol_conf_id FROM trade_symbols
WHERE symbol='XAUUSD' AND symbol_decimal=3 AND is_deleted=0 AND @vantage_gold_enabled
UNION
SELECT ags.symbol_conf_id FROM trade_account_group_symbols ags
JOIN trade_account_group ag ON ag.id=ags.account_group_id AND ag.is_deleted=0
JOIN trade_symbols ts ON ts.symbol='XAUUSD' AND ts.symbol_decimal=3 AND ts.is_deleted=0
WHERE ags.symbols='XAUUSD' AND ags.is_default=0 AND ags.is_deleted=0 AND @vantage_gold_enabled;
UPDATE trade_symbol_conf sc JOIN gold_quote_filter_conf_ids selected ON selected.id=sc.id
SET sc.quotation_conf=JSON_SET(COALESCE(NULLIF(sc.quotation_conf,''),'{}'),
  '$.ordinary',200,'$.filterNum',1,'$.discard',500,
  '$.discardRecovery',JSON_OBJECT('enabled',JSON_EXTRACT('true','$'),'maxSpreadPoints',300));
DROP TEMPORARY TABLE gold_quote_filter_conf_ids;
COMMIT;
