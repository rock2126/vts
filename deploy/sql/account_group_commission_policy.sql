-- Confirmed account-group commission policy, charged at close; no historical backfill.
-- Preserve existing symbol tiers. Remaining RAW pairs: 3.50 USD/lot;
-- remaining standard, cent and standard-demo pairs: explicit FREE.
-- Clones effective settings per group/symbol; does not modify global symbol defaults.
-- Existing explicit FREE/RATE policies and manually edited policies are not overwritten on rerun.
START TRANSACTION;
DROP TEMPORARY TABLE IF EXISTS commission_policy_seed;
CREATE TEMPORARY TABLE commission_policy_seed AS
SELECT ags.id AS account_group_symbols_id, UUID_SHORT() AS new_config_id,
       b.id AS base_config_id, c.id AS custom_config_id,
       CASE WHEN COALESCE(JSON_LENGTH(JSON_EXTRACT(COALESCE(c.transaction_fee_conf,b.transaction_fee_conf,'{}'), CONCAT('$.',COALESCE(JSON_UNQUOTE(JSON_EXTRACT(COALESCE(c.transaction_fee_conf,b.transaction_fee_conf,'{}'),'$.type')),'trade_hand')))),0)>0 THEN JSON_SET(COALESCE(c.transaction_fee_conf,b.transaction_fee_conf,'{}'),'$.policy','RATE','$.chargeTiming','CLOSE','$.policySource','existing_configuration') WHEN g.group_code='raw_mt5_real' THEN JSON_OBJECT('policy','RATE','chargeTiming','CLOSE','policySource','raw_account_3_50_per_lot','type','trade_hand','trade_hand',JSON_ARRAY(JSON_OBJECT('from',0,'to',999999999,'compute_mode','currency','market_fee',3.50,'limit_fee',3.50,'min_value',0,'max_value',999999999))) ELSE JSON_OBJECT('policy','FREE','chargeTiming','CLOSE','policySource','account_group_policy','type','trade_hand','trade_hand',JSON_ARRAY(JSON_OBJECT('from',0,'to',999999999,'compute_mode','currency','market_fee',0,'limit_fee',0,'min_value',0,'max_value',999999999))) END AS fee_conf
FROM trade_account_group_symbols ags
JOIN trade_account_group g ON g.id=ags.account_group_id
JOIN trade_symbols s ON s.symbol=ags.symbols AND s.is_deleted=0
JOIN trade_symbol_conf b ON b.id=s.symbol_conf_id
LEFT JOIN trade_symbol_conf c ON c.id=ags.symbol_conf_id AND ags.is_default=0
WHERE ags.is_deleted=0 AND g.is_deleted=0
  AND g.group_code IN ('stp_mt5_real','raw_mt5_real','usc_mt5_real','stp_mt5_demo')
  AND COALESCE(JSON_UNQUOTE(JSON_EXTRACT(COALESCE(c.transaction_fee_conf,b.transaction_fee_conf,'{}'), '$.policy')),'') NOT IN ('FREE','RATE');

INSERT INTO trade_symbol_conf (`id`, `depth_of_market`, `spread_conf`, `base_currency`, `base_currency_decimal`, `profit_currency`, `profit_currency_decimal`, `prepayment_currency`, `prepayment_currency_decimal`, `contract_size`, `calculation_type`, `quotation_size`, `trade_license`, `order_type`, `gtc`, `limit_stop_level`, `quotation_delay`, `min_trade`, `max_trade`, `trade_step`, `trade_limit`, `nominal_value`, `prepayment_conf`, `enable_holding_cost`, `holding_cost_conf`, `trade_time_conf`, `quotation_conf`, `transaction_fee_conf`)
SELECT p.new_config_id, COALESCE(c.`depth_of_market`,b.`depth_of_market`), COALESCE(c.`spread_conf`,b.`spread_conf`), COALESCE(c.`base_currency`,b.`base_currency`), COALESCE(c.`base_currency_decimal`,b.`base_currency_decimal`), COALESCE(c.`profit_currency`,b.`profit_currency`), COALESCE(c.`profit_currency_decimal`,b.`profit_currency_decimal`), COALESCE(c.`prepayment_currency`,b.`prepayment_currency`), COALESCE(c.`prepayment_currency_decimal`,b.`prepayment_currency_decimal`), COALESCE(c.`contract_size`,b.`contract_size`), COALESCE(c.`calculation_type`,b.`calculation_type`), COALESCE(c.`quotation_size`,b.`quotation_size`), COALESCE(c.`trade_license`,b.`trade_license`), COALESCE(c.`order_type`,b.`order_type`), COALESCE(c.`gtc`,b.`gtc`), COALESCE(c.`limit_stop_level`,b.`limit_stop_level`), COALESCE(c.`quotation_delay`,b.`quotation_delay`), COALESCE(c.`min_trade`,b.`min_trade`), COALESCE(c.`max_trade`,b.`max_trade`), COALESCE(c.`trade_step`,b.`trade_step`), COALESCE(c.`trade_limit`,b.`trade_limit`), COALESCE(c.`nominal_value`,b.`nominal_value`), COALESCE(c.`prepayment_conf`,b.`prepayment_conf`), COALESCE(c.`enable_holding_cost`,b.`enable_holding_cost`), COALESCE(c.`holding_cost_conf`,b.`holding_cost_conf`), COALESCE(c.`trade_time_conf`,b.`trade_time_conf`), COALESCE(c.`quotation_conf`,b.`quotation_conf`), p.fee_conf
FROM commission_policy_seed p
JOIN trade_symbol_conf b ON b.id=p.base_config_id
LEFT JOIN trade_symbol_conf c ON c.id=p.custom_config_id;

UPDATE trade_account_group_symbols ags
JOIN commission_policy_seed p ON p.account_group_symbols_id=ags.id
SET ags.symbol_conf_id=p.new_config_id,ags.is_default=0;
-- Align the existing account descriptions with the confirmed exceptions.
UPDATE trade_account_group
SET synopsis=REPLACE(REPLACE(REPLACE(synopsis,
  '无手续费','常规品种免手续费，特殊品种按费率'),
  'No Commission','Most symbols: no commission; special symbols: configured rates'),
  '無手續費','常規品種免手續費，特殊品種按費率')
WHERE group_code IN ('stp_mt5_real','usc_mt5_real','stp_mt5_demo') AND is_deleted=0;
UPDATE trade_account_group
SET synopsis=REPLACE(REPLACE(REPLACE(synopsis,
  '最高3.50USD','常规品种 3.50 USD/手，特殊品种按费率'),
  'Up to $3.50','Regular symbols: 3.50 USD/lot; special symbols: configured rates'),
  '最高3.50USD','常規品種 3.50 USD/手，特殊品種按費率')
WHERE group_code='raw_mt5_real' AND is_deleted=0;

SELECT COUNT(*) AS commission_policies_created FROM commission_policy_seed;
DROP TEMPORARY TABLE commission_policy_seed;
COMMIT;
