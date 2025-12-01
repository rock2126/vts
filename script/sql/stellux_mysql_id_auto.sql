-- 已实现
ALTER TABLE trade_holiday MODIFY id bigint NOT NULL AUTO_INCREMENT COMMENT '主健ID';  -- 修改主键自增
ALTER TABLE trade_holiday AUTO_INCREMENT = 1;   -- 修改AUTO_INCREMENT自增起始值 （设置值要小于主键最大值，否则无效）
ALTER TABLE trade_account_group MODIFY id bigint NOT NULL AUTO_INCREMENT COMMENT '主健ID';
ALTER TABLE trade_account_group AUTO_INCREMENT = 1;
-- K线和报价ID自增
ALTER TABLE market_symbol_kline MODIFY id bigint NOT NULL AUTO_INCREMENT COMMENT '主健ID';
ALTER TABLE market_symbol_kline AUTO_INCREMENT = 1;
ALTER TABLE market_symbol_price MODIFY id bigint NOT NULL AUTO_INCREMENT COMMENT '主健ID';
ALTER TABLE market_symbol_price AUTO_INCREMENT = 1;
-- 日志ID自增
ALTER TABLE blade_log_error MODIFY id bigint NOT NULL AUTO_INCREMENT COMMENT '主健ID';
ALTER TABLE blade_log_error AUTO_INCREMENT = 1;
ALTER TABLE blade_log_api MODIFY id bigint NOT NULL AUTO_INCREMENT COMMENT '主健ID';
ALTER TABLE blade_log_api AUTO_INCREMENT = 1;
ALTER TABLE blade_log_usual MODIFY id bigint NOT NULL AUTO_INCREMENT COMMENT '主健ID';
ALTER TABLE blade_log_usual AUTO_INCREMENT = 1;


-- 未实现
ALTER TABLE trade_symbols MODIFY id bigint NOT NULL AUTO_INCREMENT COMMENT '主健ID';
ALTER TABLE trade_symbols AUTO_INCREMENT = 1;
ALTER TABLE trade_symbol_group MODIFY id bigint NOT NULL AUTO_INCREMENT COMMENT '主健ID';
ALTER TABLE trade_symbol_group AUTO_INCREMENT = 1;
ALTER TABLE trade_symbol_conf MODIFY id bigint NOT NULL AUTO_INCREMENT COMMENT '主健ID';
ALTER TABLE trade_symbol_conf AUTO_INCREMENT = 1;

ALTER TABLE trade_account_group_symbols MODIFY id bigint NOT NULL AUTO_INCREMENT COMMENT '主健ID';
ALTER TABLE trade_account_group_symbols AUTO_INCREMENT = 1;
ALTER TABLE trade_money_records MODIFY id bigint NOT NULL AUTO_INCREMENT COMMENT '主健ID';
ALTER TABLE trade_money_records AUTO_INCREMENT = 1;

ALTER TABLE market_data_source MODIFY id bigint NOT NULL AUTO_INCREMENT COMMENT '主健ID';
ALTER TABLE market_data_source AUTO_INCREMENT = 1;
ALTER TABLE market_symbol MODIFY id bigint NOT NULL AUTO_INCREMENT COMMENT '主健ID';
ALTER TABLE market_symbol AUTO_INCREMENT = 1;
ALTER TABLE market_symbol_kline MODIFY id bigint NOT NULL AUTO_INCREMENT COMMENT '主健ID';
ALTER TABLE market_symbol_kline AUTO_INCREMENT = 1;
ALTER TABLE market_symbol_price MODIFY id bigint NOT NULL AUTO_INCREMENT COMMENT '主健ID';
ALTER TABLE market_symbol_price AUTO_INCREMENT = 1;

ALTER TABLE crm_bank_card MODIFY id bigint NOT NULL AUTO_INCREMENT COMMENT '主健ID';
ALTER TABLE crm_bank_card AUTO_INCREMENT = 1;
ALTER TABLE crm_client_group MODIFY id bigint NOT NULL AUTO_INCREMENT COMMENT '主健ID';
ALTER TABLE crm_client_group AUTO_INCREMENT = 1;
ALTER TABLE crm_kyc_auth MODIFY id bigint NOT NULL AUTO_INCREMENT COMMENT '主健ID';
ALTER TABLE crm_kyc_auth AUTO_INCREMENT = 1;

-- TODO 订单ID主健是否自增【待定】
ALTER TABLE trade_records MODIFY id bigint NOT NULL AUTO_INCREMENT COMMENT '主健ID';
ALTER TABLE trade_orders MODIFY id bigint NOT NULL AUTO_INCREMENT COMMENT '主健ID';
ALTER TABLE trade_bag_order MODIFY id bigint NOT NULL AUTO_INCREMENT COMMENT '主健ID';
