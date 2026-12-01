-- 当前平台使用券商报价；停用 Binance 的连接、重连和订阅。保留配置供后台查看。
UPDATE market_datasource SET status='0', connect_status='20'
WHERE LOWER(ds_type)='binance' AND is_deleted=0 AND status='1';
