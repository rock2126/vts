-- 仅为已上架且还没有自定义图标的美股补齐公司标志。
UPDATE trade_symbols
SET img_url=CONCAT('upload/symbol/',symbol,IF(symbol IN ('AAPL','AMZN','GOOG','MSFT','NVDA','TSLA'),'.NAS.png','.svg'))
WHERE classify='50' AND is_deleted=0 AND (img_url IS NULL OR TRIM(img_url)='')
  AND symbol IN ('AAPL','AMD','AMZN','AVGO','CAT','GOOG','GS','IBM','JPM','KO','MA','MCD','META','MSFT','NFLX','NKE','NVDA','ORCL','TSLA','WMT');
