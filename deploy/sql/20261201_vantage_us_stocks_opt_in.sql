-- 在 OrbStack 的 Vantage MT5 环境按需执行。股票时段使用纽约当地时间，结束时间不含端点。
-- VantageMarkets-Live 15 的这 20 个美股 CFD 共用下面的规格；各账户组有独立配置，平台佣金为零。
SET NAMES utf8mb4;
START TRANSACTION;
CREATE TEMPORARY TABLE stock_guard (ok INT NOT NULL CHECK (ok=1));
CREATE TEMPORARY TABLE stock_list (
    symbol VARCHAR(64) PRIMARY KEY, native_symbol VARCHAR(64) NOT NULL,
    description VARCHAR(128) NOT NULL, sort_num INT NOT NULL
);
INSERT INTO stock_list VALUES
  ('AAPL', 'AAPL', 'Apple Inc.', 501),
  ('NVDA', 'NVIDIA', 'NVIDIA CORP', 502),
  ('MSFT', 'MSFT', 'MICROSOFT  CORP', 503),
  ('AMZN', 'AMAZON', 'AMAZON.COM INC', 504),
  ('GOOG', 'GOOG', 'ALPHABET INC-CL C', 505),
  ('META', 'META', 'Meta Platforms Inc', 506),
  ('TSLA', 'TSLA', 'Tesla', 507),
  ('AMD', 'AMD', 'Advanced Micro Devices / AMD', 508),
  ('AVGO', 'AVGO', 'Broadcom Inc', 509),
  ('NFLX', 'NFLX', 'NETFLIX INC', 510),
  ('JPM', 'JPM', 'JPMORGAN CHASE & CO', 511),
  ('GS', 'GS', 'Goldman Sachs Group Inc', 512),
  ('MA', 'MA', 'MASTERCARD INC - A', 513),
  ('KO', 'KO', 'COCA-COLA CO/THE', 514),
  ('WMT', 'WMT', 'WALMART INC', 515),
  ('CAT', 'CAT', 'Caterpillar Inc', 516),
  ('MCD', 'MCD', 'MCDONALD''S CORP', 517),
  ('NKE', 'NKE', 'Nike Inc', 518),
  ('IBM', 'IBM', 'INTL BUSINESS MACHINES CORP', 519),
  ('ORCL', 'ORCL', 'ORACLE CORP', 520);
INSERT INTO stock_guard SELECT COUNT(*)=1 FROM market_datasource WHERE code='mt51' AND ds_type='mt5' AND is_deleted=0 AND status=1;
INSERT INTO stock_guard SELECT COUNT(*)=4 FROM trade_account_group WHERE is_deleted=0 AND status=1;
INSERT INTO trade_symbol_group(id,parent_id,group_name)
SELECT UUID_SHORT(),0,'Stocks' WHERE NOT EXISTS (SELECT 1 FROM trade_symbol_group WHERE group_name='Stocks' AND parent_id=0);
SET @stock_group=(SELECT id FROM trade_symbol_group WHERE group_name='Stocks' AND parent_id=0);
-- 防止把已有的同名产品或人工维护的合约改为本批产品。
INSERT INTO stock_guard
SELECT COUNT(*)=0 FROM stock_list l JOIN trade_symbols s ON BINARY l.symbol=BINARY s.symbol LEFT JOIN trade_symbol_conf c ON c.id=s.symbol_conf_id
WHERE s.is_deleted<>0 OR s.symbol_group_id<>@stock_group OR NOT (BINARY s.sub_symbol <=> BINARY l.native_symbol) OR
      COALESCE(JSON_UNQUOTE(JSON_EXTRACT(c.transaction_fee_conf,'$.policySource')),'')<>'platform_us_stock_zero_commission';

CREATE TEMPORARY TABLE stock_new AS
SELECT l.*,UUID_SHORT() AS conf_id FROM stock_list l LEFT JOIN trade_symbols s ON BINARY s.symbol=BINARY l.symbol WHERE s.id IS NULL;
INSERT INTO trade_symbol_conf(
    depth_of_market, spread_conf, base_currency, base_currency_decimal, profit_currency, profit_currency_decimal, prepayment_currency, prepayment_currency_decimal, contract_size, calculation_type, quotation_size, trade_license, order_type, gtc, limit_stop_level, min_trade, max_trade, trade_step, trade_limit, nominal_value, prepayment_conf, enable_holding_cost, holding_cost_conf, trade_time_conf, quotation_conf, transaction_fee_conf, id
)
SELECT
    1,
    '{"type":"float","float":{"buy":0,"sell":0}}',
    'USD',
    2,
    'USD',
    2,
    'USD',
    2,
    1,
    '20',
    1, -- 1 point = 0.01 USD
    '10',
    '10,20,30,40,50,60,70,80,90',
    '30',
    0,
    0.1,
    1500.0,
    0.1,
    0,
    9999999999999999,
    '{"mode":"fixed_leverage","fixed_leverage":{"leverage_multiple":20,"is_unilateral":false,"zero_hedged_margin":true}}',
    1,
    '{"isEnable":true,"isHoliday":true,"type":"percentageMarketPrice","buyBag":-6.0,"sellBag":2.0,"days":360,"multiplier":{"SUNDAY":0.0,"MONDAY":1.0,"TUESDAY":1.0,"WEDNESDAY":1.0,"THURSDAY":1.0,"FRIDAY":3.0,"SATURDAY":0.0}}',
    '{"SUNDAY":{"isAlone":false,"price":[],"trade":[],"timeZone":"America/New_York"},"MONDAY":{"isAlone":false,"price":[{"start":570,"end":960}],"trade":[{"start":570,"end":960}],"timeZone":"America/New_York"},"TUESDAY":{"isAlone":false,"price":[{"start":570,"end":960}],"trade":[{"start":570,"end":960}],"timeZone":"America/New_York"},"WEDNESDAY":{"isAlone":false,"price":[{"start":570,"end":960}],"trade":[{"start":570,"end":960}],"timeZone":"America/New_York"},"THURSDAY":{"isAlone":false,"price":[{"start":570,"end":960}],"trade":[{"start":570,"end":960}],"timeZone":"America/New_York"},"FRIDAY":{"isAlone":false,"price":[{"start":570,"end":960}],"trade":[{"start":570,"end":960}],"timeZone":"America/New_York"},"SATURDAY":{"isAlone":false,"price":[],"trade":[],"timeZone":"America/New_York"}}',
    '{}',
    '{"type":"trade_hand","policy":"FREE","trade_hand":[{"from":0,"to":999999999,"compute_mode":"currency","market_fee":0,"limit_fee":0,"min_value":0,"max_value":999999999}],"chargeTiming":"CLOSE","policySource":"platform_us_stock_zero_commission"}',
    n.conf_id
FROM stock_new n;

INSERT INTO trade_symbols(id,symbol,alias,symbol_group_id,symbol_conf_id,sub_symbol,data_source_code,data_source_symbol,
                         symbol_decimal,classify,status,remark,sort_num,img_url)
SELECT UUID_SHORT(),symbol,symbol,@stock_group,conf_id,native_symbol,'mt51',native_symbol,2,'50','1',description,sort_num,
       CONCAT('upload/symbol/',symbol,IF(symbol IN ('AAPL','AMZN','GOOG','MSFT','NVDA','TSLA'),'.NAS.png','.svg')) FROM stock_new;
INSERT INTO market_symbol(id,data_source_code,symbol,name,base_currency,quote_currency,price_precision,status)
SELECT UUID_SHORT(),'mt51',l.native_symbol,l.description,'USD','USD',2,'1' FROM stock_list l
WHERE NOT EXISTS (SELECT 1 FROM market_symbol m WHERE m.data_source_code='mt51' AND BINARY m.symbol=BINARY l.native_symbol);

CREATE TEMPORARY TABLE stock_groups AS
SELECT l.symbol,l.sort_num,s.symbol_conf_id AS base_id,g.id AS group_id,UUID_SHORT() AS conf_id
FROM stock_list l JOIN trade_symbols s ON BINARY s.symbol=BINARY l.symbol JOIN trade_account_group g ON g.is_deleted=0 AND g.status=1
WHERE NOT EXISTS (SELECT 1 FROM trade_account_group_symbols gs WHERE gs.account_group_id=g.id AND BINARY gs.symbols=BINARY l.symbol AND gs.is_deleted=0);
INSERT INTO trade_symbol_conf(id,depth_of_market, spread_conf, base_currency, base_currency_decimal, profit_currency, profit_currency_decimal, prepayment_currency, prepayment_currency_decimal, contract_size, calculation_type, quotation_size, trade_license, order_type, gtc, limit_stop_level, min_trade, max_trade, trade_step, trade_limit, nominal_value, prepayment_conf, enable_holding_cost, holding_cost_conf, trade_time_conf, quotation_conf, transaction_fee_conf)
SELECT g.conf_id,c.depth_of_market, c.spread_conf, c.base_currency, c.base_currency_decimal, c.profit_currency, c.profit_currency_decimal, c.prepayment_currency, c.prepayment_currency_decimal, c.contract_size, c.calculation_type, c.quotation_size, c.trade_license, c.order_type, c.gtc, c.limit_stop_level, c.min_trade, c.max_trade, c.trade_step, c.trade_limit, c.nominal_value, c.prepayment_conf, c.enable_holding_cost, c.holding_cost_conf, c.trade_time_conf, c.quotation_conf, c.transaction_fee_conf FROM stock_groups g JOIN trade_symbol_conf c ON c.id=g.base_id;
INSERT INTO trade_account_group_symbols(id,account_group_id,symbols,symbol_conf_id,is_default,sort,status,is_deleted)
SELECT UUID_SHORT(),group_id,symbol,conf_id,0,sort_num,'1',0 FROM stock_groups;
UPDATE market_datasource SET symbols=CONCAT_WS(',',NULLIF(symbols,''),'Stocks/*')
WHERE code='mt51' AND FIND_IN_SET('Stocks/*',COALESCE(symbols,''))=0;
INSERT INTO stock_guard SELECT COUNT(*)=80 FROM stock_list l
JOIN trade_account_group_symbols g ON BINARY g.symbols=BINARY l.symbol AND g.is_deleted=0 AND g.status=1
JOIN trade_symbol_conf c ON g.symbol_conf_id=c.id WHERE JSON_UNQUOTE(JSON_EXTRACT(c.transaction_fee_conf,'$.policy'))='FREE';
COMMIT;
DROP TEMPORARY TABLE stock_groups, stock_new, stock_list, stock_guard;
