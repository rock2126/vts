-- VantageMarkets-Live 15。现有环境应暂停报价写入和交易入口，并把报价归档目录及文件名同步改名。
SET NAMES utf8mb4;
START TRANSACTION;
CREATE TEMPORARY TABLE contract_guard(ok INT NOT NULL CHECK(ok=1));
INSERT INTO contract_guard SELECT COUNT(*)=1 FROM trade_symbols WHERE symbol IN ('GER30','GER40') AND is_deleted=0;
INSERT INTO contract_guard SELECT COUNT(*)=1 FROM trade_symbols WHERE symbol='USDHKD' AND is_deleted=0;
INSERT INTO contract_guard SELECT COUNT(*)=0 FROM trade_bag_order WHERE symbol IN ('GER30','GER40','USDHKD') AND status='10';
INSERT INTO contract_guard SELECT COUNT(*)=0 FROM trade_orders WHERE symbol IN ('GER30','GER40','USDHKD') AND status='20';

CREATE TEMPORARY TABLE contract_targets (id BIGINT PRIMARY KEY, target VARCHAR(10) NOT NULL);
INSERT INTO contract_targets
SELECT c.id, CASE WHEN s.symbol IN ('GER30','GER40') THEN 'GER40' WHEN s.symbol='USDHKD' THEN 'USDHKD' ELSE 'STOCK' END
FROM (
  SELECT symbol,symbol_conf_id AS id FROM trade_symbols WHERE is_deleted=0
  UNION ALL
  SELECT symbols,symbol_conf_id FROM trade_account_group_symbols WHERE is_deleted=0 AND is_default=0
) s JOIN trade_symbol_conf c ON c.id=s.id
WHERE s.symbol IN ('GER30','GER40','USDHKD') OR s.symbol IN
('AAPL','NVDA','MSFT','AMZN','GOOG','META','TSLA','AMD','AVGO','NFLX','JPM','GS','MA','KO','WMT','CAT','MCD','NKE','IBM','ORCL');
INSERT INTO contract_guard SELECT COUNT(*)=20 FROM trade_symbols WHERE is_deleted=0 AND classify='50'
AND symbol_conf_id IN (SELECT id FROM contract_targets WHERE target='STOCK');

UPDATE trade_symbol_conf c JOIN contract_targets t ON t.id=c.id
SET c.trade_license='20' WHERE t.target='USDHKD';
-- quotation_size 是报价点数，终端的 0.01 USD 等于两位报价的 1 点。
UPDATE trade_symbol_conf c JOIN contract_targets t ON t.id=c.id
SET c.quotation_size=1 WHERE t.target='STOCK';
-- 德国指数以 EUR 计价。隔夜费原值以合约基础货币计，每手每点价值 0.01 EUR。
UPDATE trade_symbol_conf c JOIN contract_targets t ON t.id=c.id SET
    c.contract_size=1,c.min_trade=0.1,c.max_trade=500,c.trade_step=0.1,c.trade_limit=0,
    c.quotation_size=1,c.limit_stop_level=50,c.depth_of_market=1,
    c.base_currency='EUR',c.profit_currency='EUR',c.prepayment_currency='EUR',c.calculation_type='20',
    c.spread_conf='{"type":"float","float":{"buy":0,"sell":0}}',
    c.prepayment_conf='{"mode":"fixed_leverage","fixed_leverage":{"leverage_multiple":500,"is_unilateral":false,"zero_hedged_margin":true}}',
    c.enable_holding_cost=1,
    c.holding_cost_conf='{"isEnable":true,"isHoliday":true,"type":"pointMode","buyBag":-395.55,"sellBag":42.05,"days":360,"multiplier":{"MONDAY":1,"TUESDAY":1,"WEDNESDAY":1,"THURSDAY":1,"FRIDAY":3,"SATURDAY":0,"SUNDAY":0}}'
WHERE t.target='GER40';

UPDATE trade_symbols SET symbol='GER40',alias=IF(alias='GER30','GER40',alias),sub_symbol='GER40',
    data_source_code='mt51',data_source_symbol='GER40',symbol_decimal=2 WHERE symbol IN ('GER30','GER40') AND is_deleted=0;
UPDATE trade_account_group_symbols SET symbols='GER40' WHERE symbols='GER30';
UPDATE market_datasource_sub_alias a JOIN market_datasource d ON d.id=a.datasource_id
SET a.alias='GER40' WHERE d.code='mt51' AND a.subscribe='GER40' AND a.alias='GER30';
INSERT INTO market_symbol(id,data_source_code,symbol,name,base_currency,quote_currency,price_precision,status)
SELECT UUID_SHORT(),'mt51','GER40','DAX Index','EUR','EUR',2,'1'
WHERE NOT EXISTS(SELECT 1 FROM market_symbol WHERE data_source_code='mt51' AND symbol='GER40');
UPDATE trade_holiday SET symbols=TRIM(BOTH ',' FROM REPLACE(CONCAT(',',symbols,','),',GER30,',',GER40,')),
    describe_info=REPLACE(describe_info,'GER30','GER40') WHERE FIND_IN_SET('GER30',symbols);
-- 沿用订单、K 线及归档校验记录的原主键、历史成交值和行情源标识。
UPDATE trade_bag_order SET symbol='GER40' WHERE symbol='GER30';
UPDATE trade_orders SET symbol='GER40' WHERE symbol='GER30';
UPDATE trade_records SET symbol='GER40' WHERE symbol='GER30';
UPDATE activity_first_deposit_order_detail SET symbol='GER40' WHERE symbol='GER30';
UPDATE market_symbol_price SET symbol='GER40' WHERE symbol='GER30';
UPDATE market_symbol_kline SET symbol='GER40' WHERE symbol='GER30';
UPDATE market_kline_calendar_archive SET symbol='GER40' WHERE symbol='GER30';
UPDATE market_kline_history_progress SET symbol='GER40' WHERE symbol='GER30';
UPDATE market_kline_rebuild_progress SET symbol='GER40' WHERE symbol='GER30';
UPDATE market_kline_write_lock SET symbol='GER40' WHERE symbol='GER30';
UPDATE market_kline_archive_receipt SET symbol='GER40' WHERE symbol='GER30';
COMMIT;
DROP TEMPORARY TABLE contract_guard,contract_targets;
