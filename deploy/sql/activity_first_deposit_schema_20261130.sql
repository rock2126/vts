-- 补齐首充活动实体和Mapper使用的表；不插入活动配置，不开启奖励，不修改资金和订单。
CREATE TABLE IF NOT EXISTS activity_first_deposit_config (
 id BIGINT NOT NULL PRIMARY KEY,
 create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
 update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
 activity_switch TINYINT(1) NOT NULL DEFAULT 0,
 activity_name VARCHAR(255), activity_duration INT,
 min_recharge_amount DECIMAL(24,8), reward_percentage DECIMAL(24,8), variety_rewards TEXT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE IF NOT EXISTS activity_first_deposit_order (
 id BIGINT NOT NULL PRIMARY KEY,
 create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
 update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
 activity_order_no VARCHAR(64), customer_uid VARCHAR(64), email VARCHAR(255), phone VARCHAR(64),
 user_id BIGINT, trade_account_id BIGINT, signup_time DATETIME, end_time DATETIME,
 status TINYINT(1) DEFAULT 0,
 total_recharge_amount DECIMAL(24,8) DEFAULT 0, remaining_reward_amount DECIMAL(24,8) DEFAULT 0,
 total_claimed_amount DECIMAL(24,8) DEFAULT 0, remaining_trade_volume DECIMAL(24,8) DEFAULT 0,
 total_trade_volume DECIMAL(24,8) DEFAULT 0, trade_order_num BIGINT DEFAULT 0,
 KEY idx_activity_order_no(activity_order_no), KEY idx_user_id(user_id), KEY idx_trade_account_id(trade_account_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
CREATE TABLE IF NOT EXISTS activity_first_deposit_order_detail (
 id BIGINT NOT NULL PRIMARY KEY,
 create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
 update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
 symbol_group_name VARCHAR(128), symbol_group_id BIGINT, symbol VARCHAR(64), status TINYINT(1) DEFAULT 0,
 trade_volume DECIMAL(24,8), settle_trade_volume DECIMAL(24,8), claimed_amount DECIMAL(24,8),
 trade_order_no VARCHAR(64), activity_order_no VARCHAR(64),
 KEY idx_trade_order_no(trade_order_no), KEY idx_activity_order_no(activity_order_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
