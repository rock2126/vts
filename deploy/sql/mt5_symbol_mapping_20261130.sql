-- MT5通用订阅范围修复，不依赖券商名称、服务器或行情源编码。
-- BTC、ETH等常见别名由运行时依据各服务器的合约目录匹配，不在SQL中写死实际合约名。
-- 手动映射继续保存在market_datasource_sub_alias，按datasource_id隔离并优先使用。
-- 保留已有映射；候选不唯一或目录中没有合约时，由管理员显式配置。
UPDATE market_datasource SET symbols=REPLACE(symbols,'Index/','Indices/')
WHERE ds_type='mt5' AND is_deleted=0;
