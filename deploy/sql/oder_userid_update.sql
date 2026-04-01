--开发及测试环境已执行
UPDATE trade_orders tmr
JOIN trade_account ta ON tmr.trade_account_id = ta.id
SET tmr.user_id = ta.client_id
WHERE ta.client_id IS NOT NULL;

--开发及测试环境已执行
UPDATE trade_records tmr
JOIN trade_account ta ON tmr.trade_account_id = ta.id
SET tmr.user_id = ta.client_id
WHERE ta.client_id IS NOT NULL;

--开发及测试环境已执行
UPDATE trade_bag_order tmr
JOIN trade_account ta ON tmr.trade_account_id = ta.id
SET tmr.user_id = ta.client_id
WHERE ta.client_id IS NOT NULL;

--开发及测试环境已执行
UPDATE trade_money_records tmr
JOIN trade_account ta ON tmr.account_id = ta.id
SET tmr.user_id = ta.client_id
WHERE ta.client_id IS NOT NULL;
