-- VantageMarkets-Live 15 quotation mapping. Contains no credentials.
-- Apply to a datasource already configured for Vantage; this script does not switch broker accounts.
-- Platform identifiers remain unchanged. GER30 is a legacy platform code: its Vantage underlying is GER40 (DAX40).
START TRANSACTION;
SET @vantage_ds_id = (SELECT id FROM market_datasource WHERE code='mt51' AND ds_type='mt5' AND is_deleted=0 AND name LIKE '%Vantage%' LIMIT 1);

UPDATE market_datasource SET symbols=REPLACE(symbols,'Index/','Indices/') WHERE id=@vantage_ds_id;

UPDATE market_datasource_sub_alias existing
JOIN (
  SELECT 'BTC' alias, 'BTCUSD' subscribe UNION ALL SELECT 'ETH','ETHUSD'
  UNION ALL SELECT 'SOL','SOLUSD' UNION ALL SELECT 'LTC','LTCUSD' UNION ALL SELECT 'DOGE','DOGUSD'
  UNION ALL SELECT 'USOIL','USOUSD' UNION ALL SELECT 'UKOIL','UKOUSD'
  UNION ALL SELECT 'US30','DJ30' UNION ALL SELECT 'US500','SP500' UNION ALL SELECT 'JPN225','Nikkei225'
  UNION ALL SELECT 'CHA50','CHINA50' UNION ALL SELECT 'GER30','GER40'
) desired ON desired.alias=existing.alias
SET existing.subscribe=desired.subscribe WHERE existing.datasource_id=@vantage_ds_id;

INSERT INTO market_datasource_sub_alias (datasource_id,subscribe,alias)
SELECT @vantage_ds_id,desired.subscribe,desired.alias FROM (
  SELECT 'BTC' alias, 'BTCUSD' subscribe UNION ALL SELECT 'ETH','ETHUSD'
  UNION ALL SELECT 'SOL','SOLUSD' UNION ALL SELECT 'LTC','LTCUSD' UNION ALL SELECT 'DOGE','DOGUSD'
  UNION ALL SELECT 'USOIL','USOUSD' UNION ALL SELECT 'UKOIL','UKOUSD'
  UNION ALL SELECT 'US30','DJ30' UNION ALL SELECT 'US500','SP500' UNION ALL SELECT 'JPN225','Nikkei225'
  UNION ALL SELECT 'CHA50','CHINA50' UNION ALL SELECT 'GER30','GER40'
) desired WHERE @vantage_ds_id IS NOT NULL AND NOT EXISTS (
  SELECT 1 FROM market_datasource_sub_alias existing WHERE existing.datasource_id=@vantage_ds_id AND existing.alias=desired.alias
);
COMMIT;
