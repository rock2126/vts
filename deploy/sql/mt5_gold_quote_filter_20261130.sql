-- 调整MT5黄金品种的报价过滤，不依赖券商名称、服务器或行情源编码。
-- 不修改合约、点差加点、订单或资金数据。
-- 按品种自身价格精度换算：普通0.20美元、丢弃0.50美元、恢复点差上限0.30美元。
-- 例如平台精度为3位时分别为200、500、300点；精度为2位时分别为20、50、30点。
-- filterNum=1表示先过滤1条超过普通阈值的报价，下一条仍越界时放行，优先保证连续性。
-- 丢弃恢复要求同源至少5条报价、持续至少2秒，点差上限按该品种精度换算。
-- 基础配置和现有四个账户组的黄金专属配置一起更新，避免组配置覆盖基础配置。
START TRANSACTION;
SET @mt5_gold_enabled = EXISTS (
  SELECT 1 FROM market_datasource WHERE ds_type='mt5' AND status='1' AND is_deleted=0
);
CREATE TEMPORARY TABLE gold_quote_filter_conf_ids (id BIGINT PRIMARY KEY, point_factor DECIMAL(20,0) NOT NULL);
INSERT IGNORE INTO gold_quote_filter_conf_ids
SELECT symbol_conf_id,CAST(POW(10,symbol_decimal) AS DECIMAL(20,0)) FROM trade_symbols
WHERE symbol='XAUUSD' AND data_source_code='mt5' AND symbol_decimal BETWEEN 0 AND 18 AND is_deleted=0 AND @mt5_gold_enabled
UNION
SELECT ags.symbol_conf_id,CAST(POW(10,ts.symbol_decimal) AS DECIMAL(20,0)) FROM trade_account_group_symbols ags
JOIN trade_account_group ag ON ag.id=ags.account_group_id AND ag.is_deleted=0
JOIN trade_symbols ts ON ts.symbol='XAUUSD' AND ts.data_source_code='mt5' AND ts.symbol_decimal BETWEEN 0 AND 18 AND ts.is_deleted=0
WHERE ags.symbols='XAUUSD' AND ags.is_default=0 AND ags.is_deleted=0 AND @mt5_gold_enabled;
UPDATE trade_symbol_conf sc JOIN gold_quote_filter_conf_ids selected ON selected.id=sc.id
SET sc.quotation_conf=JSON_SET(COALESCE(NULLIF(sc.quotation_conf,''),'{}'),
  '$.ordinary',0.20*selected.point_factor,'$.filterNum',1,'$.discard',0.50*selected.point_factor,
  '$.discardRecovery',JSON_OBJECT('enabled',JSON_EXTRACT('true','$'),'maxSpreadPoints',0.30*selected.point_factor));
DROP TEMPORARY TABLE gold_quote_filter_conf_ids;
COMMIT;
