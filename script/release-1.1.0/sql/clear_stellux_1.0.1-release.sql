
-- 清理blade-log日志数据 ----------------------------------------------------------------------
truncate table blade_log_api;
truncate table blade_log_error;
truncate table blade_log_usual;

-- 清理blade-message数据 ----------------------------------------------------------------------
truncate table blade_message;
truncate table blade_message_log;
-- TODO 清理模版

-- 清理blade-email数据 ----------------------------------------------------------------------
truncate table blade_email_config;
truncate table blade_email_inbox;
truncate table blade_email_outbox;
truncate table blade_email_plat_address;
truncate table blade_email_plat_from;
truncate table blade_email_strategy;
-- TODO 清理模版

-- 清理blade-resource数据 ----------------------------------------------------------------------
-- truncate table blade_attach;
-- truncate table blade_oss;
-- truncate table blade_sms;

-- 清理trade-websocket数据 ----------------------------------------------------------------------
truncate table trade_websocket_client_info;

-- 清理blade-license授权数据 ----------------------------------------------------------------------
truncate table license_current_auth;
truncate table license_tenant;
truncate table license_trade_amount_records;

-------------------------------------------------------------------------------------------------------

-- 清理统计报表归档数据
truncate table operation_stat_user;
truncate table operation_user_daymoney;
truncate table operation_active_user_report_month;
truncate table operation_channel_relayion;

-- 清理交易账户、订单等信息
truncate table trade_account;
truncate table trade_bag_order;
truncate table trade_money_records;
truncate table trade_orders;
truncate table trade_records;

-- 清理客户、经理、银行卡、KYC信息
truncate table crm_bank_card;
truncate table crm_client;
truncate table crm_kyc_auth;
truncate table crm_manager;
truncate table trade_delay_user;
-- 清理除系统默认用户外的所有用户信息和权限配置数据
delete from blade_user_dept where user_id not like "112359882173867520%";
delete from blade_user where id not like "112359882173867520%";

-- 清理业务线
truncate table crm_client_group;
-- 清理账户组、品种，及配置
truncate table trade_account_group;
truncate table trade_account_group_symbols;
truncate table trade_symbol_conf;
truncate table trade_symbol_group;
truncate table trade_symbols;

-- 清理支付
truncate table payment_callback_log;
truncate table payment_channel_config;
truncate table payment_channel_language;
truncate table payment_deposit_fill_order;
truncate table payment_deposit_order;
truncate table payment_exchange_rate;
truncate table payment_exchange_rate_log;
truncate table payment_receive_resource;
truncate table payment_recharge_address;
truncate table payment_withdrawal_address;
truncate table payment_withdrawal_bank;
truncate table payment_withdrawal_order;

-- 清理跟单
truncate table follow_follower;
truncate table follow_follower_orders;
truncate table follow_follower_record;
truncate table follow_lead;
truncate table follow_lead_orders;
truncate table follow_profit_sharing_record;
truncate table follow_trade_account_earning;
