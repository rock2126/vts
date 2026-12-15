-- Remove the retired Binance quote provider and its runtime quote sources.
START TRANSACTION;

UPDATE bladex.blade_dict_biz
SET is_deleted = 1
WHERE code = 'market_quote_source_type'
  AND (dict_key = 'Binance' OR dict_value LIKE '%"BINANCE"%')
  AND is_deleted = 0;

DELETE alias
FROM bladex.market_quote_source_sub_alias alias
JOIN bladex.market_quote_source source ON source.id = alias.quote_source_id
WHERE LOWER(source.quote_source_type) = 'binance'
   OR LOWER(source.code) REGEXP '^binance';

DELETE FROM bladex.market_symbol
WHERE LOWER(quote_source_code) REGEXP '^binance';

DELETE FROM bladex.market_quote_source
WHERE LOWER(quote_source_type) = 'binance'
   OR LOWER(code) REGEXP '^binance';

DELETE FROM bladex.market_quote_provider
WHERE LOWER(code) = 'binance';

COMMIT;
