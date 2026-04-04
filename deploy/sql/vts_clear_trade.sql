------------------------------------ 清理交易数据 ------------------------------------

-- 清理运营统计数据
truncate table operation_user_daymoney;
truncate table operation_active_user_report_month;
truncate table operation_channel_relayion;
truncate table operation_stat_user;

-- 清理客户数据
truncate table crm_client;
truncate table crm_bank_card;
truncate table crm_kyc_auth;
truncate table crm_manager;

-- 清理订单数据
truncate table trade_bag_order;
truncate table trade_orders;
truncate table trade_records;

-- 清理交易账户
truncate table trade_account;
-- 清理资金变更记录
truncate table trade_money_records;
-- 清理延迟成交用户数据
truncate table trade_delay_user;

-- 清理除管理员外的其他用户及关联权限
delete from blade_user where id not in (1123598821738675201, 1123598821738675202, 1123598821738675203, 1123598821738675204);
delete from blade_user_dept where user_id not in (1123598821738675201, 1123598821738675202, 1123598821738675203, 1123598821738675204);
