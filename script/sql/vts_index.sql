-- 创建索引
CREATE INDEX idx_user_query ON blade_user(account, email, phone, status, is_deleted);
create INDEX idx_trade_account_query ON trade_account(client_id, account_group_id, status, is_deleted);
create INDEX idx_trade_money_records_query ON trade_money_records(account_id, type);

-- 成交记录索引
create INDEX idx_trade_records_query ON trade_records(trade_account_id, order_id, bag_order_id, symbol, mode, buy_sell, in_out);
create INDEX idx_order_inout_query ON trade_records(order_id, bag_order_id, in_out);

create INDEX idx_code_symbol_type_time ON market_symbol_kline(data_source_code, symbol, kline_type, kline_time);
create INDEX idx_netting_query_bag_order ON trade_bag_order(trade_account_id, symbol, mode, status, margin_type);
create INDEX idx_order_repeat_count ON trade_orders(trade_account_id, symbol, type, status, execute_order_id, buy_sell, order_volume);

-- 订单快速查询索引
create INDEX idx_bag_order_quick_query ON trade_bag_order(trade_account_id, status);
create INDEX idx_order_quick_query ON trade_orders(trade_account_id, status);


-- 没有添加的索引
create INDEX idx_trade_holiday_query ON trade_holiday(symbols, status, is_deleted);
create INDEX idx_trade_account_group_query ON trade_account_group(group_code, status, order_mode, is_simulate, is_deleted);
create INDEX idx_market_symbol_query ON market_symbol(data_source_code, symbol);
create INDEX idx_trade_account_group_symbols_query ON trade_account_group_symbols(account_group_id, symbols, is_default, status, is_deleted);
create INDEX idx_trade_symbols_query ON trade_symbols(symbol, symbol_conf_id, status, is_deleted);

-- 删除索引
ALTER TABLE blade_user DROP INDEX idx_user_query;
ALTER TABLE trade_account DROP INDEX idx_trade_account_query;
ALTER TABLE trade_money_records DROP INDEX idx_trade_money_records_query;

ALTER TABLE trade_records DROP INDEX idx_trade_records_query;
ALTER TABLE trade_records DROP INDEX idx_order_inout_query;

ALTER TABLE trade_holiday DROP INDEX idx_trade_holiday_query;
ALTER TABLE trade_account_group DROP INDEX idx_trade_account_group_query;
ALTER TABLE market_symbol DROP INDEX idx_market_symbol_query;
ALTER TABLE trade_account_group_symbols DROP INDEX idx_trade_account_group_symbols_query;
ALTER TABLE trade_symbols DROP INDEX idx_trade_symbols_query;
