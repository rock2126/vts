use `trade-market`;

-- 初始化行情源
INSERT INTO market_data_source(id, name, code, img_url, sync_symbol_url, sync_kline_url, status, remark, create_time)
VALUES(1, '火币数据源', 'huobi', 'https://${域名}/trade/upload/datasource/huobi.png', 'http://localhost:8203/huobi/common/symbols', 'http://localhost:8203/huobi/market/history/kline/%s/%s/%s', '1', '', '2024-05-17 16:51:28');
INSERT INTO market_data_source(id, name, code, img_url, sync_symbol_url, sync_kline_url, status, remark, create_time)
VALUES(2, '币安数据源', 'binance', 'https://${域名}/trade/upload/datasource/binance.png', 'http://localhost:8204/binance/common/symbols', 'http://localhost:8204/binance/market/kline/%s/%s/%s', '1', '', '2024-06-18 10:31:56');
INSERT INTO market_data_source(id, name, code, img_url, sync_symbol_url, sync_kline_url, status, remark, create_time)
VALUES(3, 'MT5数据源', 'mt5', 'https://${域名}/trade/upload/datasource/mt5.png', 'http://localhost:8205/mt5/common/symbols', 'http://localhost:8205/mt5/market/kline/%s/%s/%s', '1', '', '2024-07-10 14:27:18');
INSERT INTO market_data_source(id, name, code, img_url, sync_symbol_url, sync_kline_url, status, remark, create_time)
VALUES(4, 'PrimeXM行情源', 'primexm', 'https://${域名}/trade/upload/datasource/primexm.png', 'http://localhost:8206/primexm/common/symbols', '', '1', '', '2025-02-06 10:49:10');
