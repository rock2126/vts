-- ================================================================
-- blade_message_template_language 表结构 & 全量初始化数据
-- 覆盖  blade_message_template（全量 20 条）
--       blade_message_template_language（16 个 templateCode × 3 语言）
-- 幂等：所有 INSERT 均使用 INSERT IGNORE
-- ================================================================

-- ----------------------------------------------------------------
-- DDL
-- ----------------------------------------------------------------
CREATE TABLE IF NOT EXISTS `blade_message_template_language` (
  `id`            bigint       NOT NULL COMMENT '主键',
  `template_id`   bigint       DEFAULT NULL COMMENT '模板ID（关联 blade_message_template.id）',
  `template_code` varchar(255) DEFAULT NULL COMMENT '模板CODE',
  `title`         varchar(500) DEFAULT NULL COMMENT '标题',
  `content`       text         COMMENT '正文（支持 {variable} 占位符）',
  `language`      varchar(50)  DEFAULT NULL COMMENT '语言标识 zh-TW / zh-CN / en-US',
  `remark`        varchar(500) DEFAULT NULL COMMENT '备注',
  `create_time`   datetime     DEFAULT NULL COMMENT '创建时间',
  `update_time`   datetime     DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_template_id`   (`template_id`),
  KEY `idx_template_code` (`template_code`),
  KEY `idx_language`      (`language`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='站内信消息多语言模版';

-- ================================================================
-- blade_message_template — 全量 20 条
-- type=1 站内信；grade=10 普通；send_switch=1 启用；is_save=1 保存记录
-- ================================================================
INSERT IGNORE INTO `blade_message_template`
  (`id`, `code`, `type`, `title`, `content`, `grade`, `language`, `send_switch`, `is_save`, `remark`, `create_time`)
VALUES
  -- ---- 原始 11 条（来自系统初始化）----------------------------------
  ( 1, 'vts-test',                    '1', '消息发送测试',       '消息发送测试',                                                                                                                  '10', 'zh-CN', 1, 1, '消息发送测试',       '2024-09-20 07:31:30'),
  ( 2, 'msg-kyc-auth',                '1', 'KYC状态提醒',        '[account={account}] 您的实名认证 {结果}',                                                                                       '10', 'zh-CN', 1, 1, '',                  '2024-09-23 03:34:07'),
  ( 3, 'msg-account-status',          '1', '交易账户状态提醒',   '您的账户 [accountId={accountId}] 已 [status={status}]。',                                                                      '10', 'zh-CN', 1, 1, '',                  '2024-09-23 03:35:42'),
  ( 4, 'msg-account-money-change',    '1', '账户资金变动提醒',   '您的账户 [accountId={accountId}] 已 [type={type}] [money={money}] USD。',                                                      '10', 'zh-CN', 0, 1, '',                  '2024-09-23 03:37:11'),
  ( 5, 'msg-order-create',            '1', '订单创建提醒',       '您已成功创建订单 [orderId={orderId}]',                                                                                         '10', 'zh-CN', 0, 1, '',                  '2024-09-23 03:38:19'),
  ( 6, 'msg-margin-listener',         '1', 'Margin Tips',        'Your account position has reached the margin call ratio/forced liquidation ratio',                                               '10', 'en-US', 1, 1, '',                  '2024-09-23 03:39:01'),
  ( 7, 'msg-kyc-examine',             '1', 'KYC审核提醒',        '您有新的审核任务需要审核',                                                                                                     '10', 'zh-CN', 1, 1, '',                  '2024-09-23 03:42:22'),
  ( 8, 'msg-recharge-cashout-examine','1', '出入金审核提醒',     '您有新的出入金任务需要审核',                                                                                                   '10', 'zh-CN', 1, 1, '',                  '2024-09-23 03:42:47'),
  ( 9, 'msg-client-margin',           '1', 'Position alert',     'Your account [account={account}] position has reached [type={type}] ratio',                                                     '10', 'en-US', 1, 1, '',                  '2024-09-23 03:43:29'),
  (10, 'msg-order-trade',             '1', 'Order Completed',    'Order [symbol={symbol}] [tradeVolume={tradeVolume}] [tradeDirection={tradeDirection}] Lot successful',                           '10', 'en-US', 1, 1, '',                  '2024-09-26 08:12:35'),
  (11, 'msg-client-margin',           '1', '保证金变更提醒',     'Your account [account={account}] position has reached {type} ratio',                                                            '10', 'zh-CN', 1, 1, '',                  '2024-11-11 02:48:31'),
  -- ---- 补充 9 条（业务版本迭代新增，来自 MessagePushEnum）------------
  (12, 'delegated',                   '1', '订单成交通知',       '您的委托单 {orderId} 已成交，品种：{symbol}，方向：{tradeDirection}，成交量：{tradeVolume}，价格：{price}',                     '10', 'zh-CN', 1, 1, '订单委托成交推送',   '2026-04-06 09:40:10'),
  (13, 'forced_liquidation',          '1', '强制平仓通知',       '您的订单 {orderNo} 已触发强制平仓，交易账户：{tradeAccountId}，方向：{orderDirection}，量：{tradeVolume}，价格：{price}',       '10', 'zh-CN', 1, 1, '爆仓/强平推送',      '2026-04-06 09:40:10'),
  (14, 'insufficient_margin_account', '1', '账户保证金不足预警', '您的交易账户 {tradeAccountId} 保证金比例已达 {marginRatio}%，请及时补充以避免强制平仓',                                         '10', 'zh-CN', 1, 1, '账户净值预警推送',   '2026-04-06 09:40:10'),
  (15, 'insufficient_margin_order',   '1', '逐仓保证金不足预警', '您的订单 {orderNo} 保证金比例已达 {marginRatio}%，交易账户：{tradeAccountId}，请及时处理',                                      '10', 'zh-CN', 1, 1, '逐仓订单预警推送',   '2026-04-06 09:40:10'),
  (16, 'kyc_auth',                    '1', 'KYC认证结果通知',    '尊敬的 {userUid}，您的KYC认证结果：{status}。{remark}',                                                                         '10', 'zh-CN', 1, 1, 'KYC审核结果推送',   '2026-04-06 09:40:10'),
  (17, 'register',                    '1', '注册成功欢迎',       '欢迎您，{userUid}！注册成功，欢迎开始您的交易之旅',                                                                             '10', 'zh-CN', 1, 1, '用户注册欢迎推送',   '2026-04-06 09:40:10'),
  (18, 'deposit',                     '1', '入金结果通知',       '尊敬的 {userUid}，您的入金 {money} USD 审核结果：{status}',                                                                     '10', 'zh-CN', 1, 1, '入金审核结果推送',   '2026-04-06 09:40:10'),
  (19, 'withdrawal',                  '1', '出金结果通知',       '尊敬的 {userUid}，您的出金 {money} USD 审核结果：{status}',                                                                     '10', 'zh-CN', 1, 1, '出金审核结果推送',   '2026-04-06 09:40:10'),
  (20, 'login',                       '1', '登录通知',           '您的账户 {userUid} 已登录，如非本人操作请及时修改密码',                                                                         '10', 'zh-CN', 1, 1, '用户登录通知',       '2026-04-06 09:41:14');

-- ================================================================
-- blade_message_template_language — 全量 48 条
-- 16 个活跃 templateCode × 3 语言 (zh-TW / zh-CN / en-US)
-- 备注：vts-test / msg-margin-listener / msg-order-trade 为测试/遗留
--       模板，不在业务消息推送路径中，无需多语言条目
-- ================================================================
INSERT IGNORE INTO `blade_message_template_language`
  (`id`, `template_id`, `template_code`, `title`, `content`, `language`, `remark`, `create_time`, `update_time`)
VALUES

-- ----------------------------------------------------------------
-- 1. msg-kyc-auth (template_id=2)
--    来源: trade-crm SendMessageServiceImpl.msgKycAuth()
--    参数: status
-- ----------------------------------------------------------------
(1,  2, 'msg-kyc-auth', 'KYC 狀態提醒',
 '您的實名認證申請已處理，結果：{status}。如有疑問請聯繫客服。',
 'zh-TW', '', NOW(), NOW()),

(2,  2, 'msg-kyc-auth', 'KYC 状态提醒',
 '您的实名认证申请已处理，结果：{status}。如有疑问请联系客服。',
 'zh-CN', '', NOW(), NOW()),

(33, 2, 'msg-kyc-auth', 'KYC Status Notification',
 'Your identity verification request has been processed. Result: {status}. Please contact support if you have any questions.',
 'en-US', '', NOW(), NOW()),

-- ----------------------------------------------------------------
-- 2. msg-account-status (template_id=3)
--    来源: trade-core SendMessageServiceImpl.msgAccountStatus()
--    参数: accountId, status
-- ----------------------------------------------------------------
(3,  3, 'msg-account-status', '交易帳號狀態提醒',
 '您的交易帳號 {accountId} 狀態已變更為 {status}。',
 'zh-TW', '', NOW(), NOW()),

(4,  3, 'msg-account-status', '交易账户状态提醒',
 '您的交易账户 {accountId} 状态已变更为 {status}。',
 'zh-CN', '', NOW(), NOW()),

(34, 3, 'msg-account-status', 'Trading Account Status Update',
 'Your trading account {accountId} status has been changed to {status}.',
 'en-US', '', NOW(), NOW()),

-- ----------------------------------------------------------------
-- 3. msg-account-money-change (template_id=4)
--    来源: trade-core SendMessageServiceImpl.msgAccountMoneyChange()
--    参数: accountId, type, money
-- ----------------------------------------------------------------
(5,  4, 'msg-account-money-change', '帳戶資金變動提醒',
 '您的帳號 {accountId} 已{type} {money} USD，請查看最新餘額。',
 'zh-TW', '', NOW(), NOW()),

(6,  4, 'msg-account-money-change', '账户资金变动提醒',
 '您的账户 {accountId} 已{type} {money} USD，请查看最新余额。',
 'zh-CN', '', NOW(), NOW()),

(35, 4, 'msg-account-money-change', 'Account Fund Change Alert',
 'Your account {accountId} has {type} {money} USD. Please check your latest balance.',
 'en-US', '', NOW(), NOW()),

-- ----------------------------------------------------------------
-- 4. msg-order-create (template_id=5)
--    来源: trade-core SendMessageServiceImpl.msgOrderCreate()
--    参数: orderId
-- ----------------------------------------------------------------
(7,  5, 'msg-order-create', '訂單創建成功',
 '您的訂單 {orderId} 已成功提交，請等待成交。',
 'zh-TW', '', NOW(), NOW()),

(8,  5, 'msg-order-create', '订单创建成功',
 '您的订单 {orderId} 已成功提交，请等待成交。',
 'zh-CN', '', NOW(), NOW()),

(36, 5, 'msg-order-create', 'Order Submitted',
 'Your order {orderId} has been successfully submitted. Please wait for execution.',
 'en-US', '', NOW(), NOW()),

-- ----------------------------------------------------------------
-- 5. msg-kyc-examine (template_id=7)
--    来源: trade-crm SendMessageServiceImpl.msgKycExamine()
--    参数: status
-- ----------------------------------------------------------------
(9,  7, 'msg-kyc-examine', 'KYC 審核提醒',
 '您有新的KYC任務需要審核，當前狀態：{status}。',
 'zh-TW', '', NOW(), NOW()),

(10, 7, 'msg-kyc-examine', 'KYC 审核提醒',
 '您有新的KYC任务需要审核，当前状态：{status}。',
 'zh-CN', '', NOW(), NOW()),

(37, 7, 'msg-kyc-examine', 'KYC Review Reminder',
 'You have a new KYC review task. Current status: {status}.',
 'en-US', '', NOW(), NOW()),

-- ----------------------------------------------------------------
-- 6. msg-recharge-cashout-examine (template_id=8)
--    来源: trade-core SendMessageServiceImpl.msgRechargeCashoutExamine()
--    参数: accountId, type
-- ----------------------------------------------------------------
(11, 8, 'msg-recharge-cashout-examine', '出入金審核提醒',
 '您的帳號 {accountId} 的{type}申請已提交，正在審核中，請耐心等待。',
 'zh-TW', '', NOW(), NOW()),

(12, 8, 'msg-recharge-cashout-examine', '出入金审核提醒',
 '您的账户 {accountId} 的{type}申请已提交，正在审核中，请耐心等待。',
 'zh-CN', '', NOW(), NOW()),

(38, 8, 'msg-recharge-cashout-examine', 'Deposit/Withdrawal Review Reminder',
 'Your account {accountId} {type} request has been submitted and is under review. Please wait.',
 'en-US', '', NOW(), NOW()),

-- ----------------------------------------------------------------
-- 7. msg-client-margin (template_id=9)
--    来源: trade-core SendMessageServiceImpl.msgClientMargin()
--    参数: account, bagOrderId, type
-- ----------------------------------------------------------------
(13, 9, 'msg-client-margin', '倉位保證金預警',
 '帳號 {account} 的倉位 {bagOrderId} 已達到 {type} 預警比例，請注意風險管理。',
 'zh-TW', '', NOW(), NOW()),

(14, 9, 'msg-client-margin', '仓位保证金预警',
 '账户 {account} 的仓位 {bagOrderId} 已达到 {type} 预警比例，请注意风险管理。',
 'zh-CN', '', NOW(), NOW()),

(39, 9, 'msg-client-margin', 'Position Margin Warning',
 'Account {account} position {bagOrderId} has reached the {type} margin warning threshold. Please manage your risk.',
 'en-US', '', NOW(), NOW()),

-- ----------------------------------------------------------------
-- 8. delegated (template_id=12) — 委托成交
--    来源: trade-core SendMessageServiceImpl.msgOrderTrade()
--    参数: orderId, tradeVolume, symbol, orderType,
--          tradeDirection, tradeAccountId, userUid, price
-- ----------------------------------------------------------------
(15, 12, 'delegated', '訂單成交通知',
 '您的委託單 {orderId} 已成交。品種：{symbol}，方向：{tradeDirection}，成交量：{tradeVolume} 手，成交價：{price}。',
 'zh-TW', '', NOW(), NOW()),

(16, 12, 'delegated', '订单成交通知',
 '您的委托单 {orderId} 已成交。品种：{symbol}，方向：{tradeDirection}，成交量：{tradeVolume} 手，成交价：{price}。',
 'zh-CN', '', NOW(), NOW()),

(40, 12, 'delegated', 'Order Filled',
 'Your order {orderId} has been filled. Symbol: {symbol}, Direction: {tradeDirection}, Volume: {tradeVolume} lot(s), Price: {price}.',
 'en-US', '', NOW(), NOW()),

-- ----------------------------------------------------------------
-- 9. forced_liquidation (template_id=13) — 强平通知
--    来源: trade-listener SendMessageServiceImpl.msgMarginListenerPush()
--    参数: orderNo, tradeAccountId, orderDirection, tradeVolume, price
-- ----------------------------------------------------------------
(17, 13, 'forced_liquidation', '強制平倉通知',
 '您的訂單 {orderNo} 已觸發強制平倉。帳號：{tradeAccountId}，方向：{orderDirection}，量：{tradeVolume} 手，平倉價：{price}。請儘快補充保證金防止再次強平。',
 'zh-TW', '', NOW(), NOW()),

(18, 13, 'forced_liquidation', '强制平仓通知',
 '您的订单 {orderNo} 已触发强制平仓。账户：{tradeAccountId}，方向：{orderDirection}，量：{tradeVolume} 手，平仓价：{price}。请尽快补充保证金防止再次强平。',
 'zh-CN', '', NOW(), NOW()),

(41, 13, 'forced_liquidation', 'Forced Liquidation Notice',
 'Your order {orderNo} has been forcibly liquidated. Account: {tradeAccountId}, Direction: {orderDirection}, Volume: {tradeVolume} lot(s), Price: {price}. Please deposit funds promptly to avoid further liquidation.',
 'en-US', '', NOW(), NOW()),

-- ----------------------------------------------------------------
-- 10. insufficient_margin_account (template_id=14) — 账户保证金不足
--     来源: trade-listener SendMessageServiceImpl.msgMarginPush()
--     参数: marginRatio, tradeAccountId, userUid
-- ----------------------------------------------------------------
(19, 14, 'insufficient_margin_account', '帳戶保證金不足預警',
 '尊敬的 {userUid}，您的交易帳號 {tradeAccountId} 保證金比例已達 {marginRatio}%，存在爆倉風險，請儘快補充保證金或減少持倉。',
 'zh-TW', '', NOW(), NOW()),

(20, 14, 'insufficient_margin_account', '账户保证金不足预警',
 '尊敬的 {userUid}，您的交易账户 {tradeAccountId} 保证金比例已达 {marginRatio}%，存在爆仓风险，请尽快补充保证金或减少持仓。',
 'zh-CN', '', NOW(), NOW()),

(42, 14, 'insufficient_margin_account', 'Insufficient Margin Warning',
 'Dear {userUid}, your trading account {tradeAccountId} margin ratio has reached {marginRatio}%. There is a risk of liquidation. Please deposit funds or reduce positions immediately.',
 'en-US', '', NOW(), NOW()),

-- ----------------------------------------------------------------
-- 11. insufficient_margin_order (template_id=15) — 逐仓保证金不足
--     来源: trade-listener SendMessageServiceImpl.msgMarginOrderPush()
--     参数: orderNo, marginRatio, tradeAccountId, userUid
-- ----------------------------------------------------------------
(21, 15, 'insufficient_margin_order', '逐倉訂單保證金不足預警',
 '尊敬的 {userUid}，您的訂單 {orderNo} 保證金比例已達 {marginRatio}%，帳號：{tradeAccountId}，請及時補充保證金或平倉處理。',
 'zh-TW', '', NOW(), NOW()),

(22, 15, 'insufficient_margin_order', '逐仓订单保证金不足预警',
 '尊敬的 {userUid}，您的订单 {orderNo} 保证金比例已达 {marginRatio}%，账户：{tradeAccountId}，请及时补充保证金或平仓处理。',
 'zh-CN', '', NOW(), NOW()),

(43, 15, 'insufficient_margin_order', 'Isolated Margin Insufficient Warning',
 'Dear {userUid}, your isolated order {orderNo} margin ratio has reached {marginRatio}%. Account: {tradeAccountId}. Please add margin or close the position in time.',
 'en-US', '', NOW(), NOW()),

-- ----------------------------------------------------------------
-- 12. kyc_auth (template_id=16)
--     来源: trade-crm SendSmsServiceImpl.sendKycAuthMsg()
--     参数: userUid, status, remark
-- ----------------------------------------------------------------
(23, 16, 'kyc_auth', 'KYC 認證結果通知',
 '尊敬的 {userUid}，您的KYC認證結果：{status}。{remark}',
 'zh-TW', '', NOW(), NOW()),

(24, 16, 'kyc_auth', 'KYC 认证结果通知',
 '尊敬的 {userUid}，您的KYC认证结果：{status}。{remark}',
 'zh-CN', '', NOW(), NOW()),

(44, 16, 'kyc_auth', 'KYC Verification Result',
 'Dear {userUid}, your KYC verification result: {status}. {remark}',
 'en-US', '', NOW(), NOW()),

-- ----------------------------------------------------------------
-- 13. register (template_id=17)
--     来源: trade-crm SendSmsServiceImpl.sendRegisterMsg()
--     参数: userUid
-- ----------------------------------------------------------------
(25, 17, 'register', '歡迎加入',
 '歡迎您，{userUid}！您已成功完成註冊，開始您的專業交易之旅吧！',
 'zh-TW', '', NOW(), NOW()),

(26, 17, 'register', '欢迎加入',
 '欢迎您，{userUid}！您已成功完成注册，开始您的专业交易之旅吧！',
 'zh-CN', '', NOW(), NOW()),

(45, 17, 'register', 'Welcome to the Platform',
 'Welcome, {userUid}! Your registration is complete. Start your professional trading journey now!',
 'en-US', '', NOW(), NOW()),

-- ----------------------------------------------------------------
-- 14. deposit (template_id=18)
--     来源: trade-payment DepositOrderServiceImpl / DepositFillOrderServiceImpl
--     参数: userUid, money, status
-- ----------------------------------------------------------------
(27, 18, 'deposit', '入金結果通知',
 '尊敬的 {userUid}，您的入金申請 {money} USD 審核結果：{status}。如有疑問請聯繫客服。',
 'zh-TW', '', NOW(), NOW()),

(28, 18, 'deposit', '入金结果通知',
 '尊敬的 {userUid}，您的入金申请 {money} USD 审核结果：{status}。如有疑问请联系客服。',
 'zh-CN', '', NOW(), NOW()),

(46, 18, 'deposit', 'Deposit Result Notification',
 'Dear {userUid}, your deposit request of {money} USD has been reviewed. Result: {status}. Please contact support if you have questions.',
 'en-US', '', NOW(), NOW()),

-- ----------------------------------------------------------------
-- 15. withdrawal (template_id=19)
--     来源: trade-payment WithdrawalOrderServiceImpl
--     参数: userUid, money, status
-- ----------------------------------------------------------------
(29, 19, 'withdrawal', '出金結果通知',
 '尊敬的 {userUid}，您的出金申請 {money} USD 審核結果：{status}。如有疑問請聯繫客服。',
 'zh-TW', '', NOW(), NOW()),

(30, 19, 'withdrawal', '出金结果通知',
 '尊敬的 {userUid}，您的出金申请 {money} USD 审核结果：{status}。如有疑问请联系客服。',
 'zh-CN', '', NOW(), NOW()),

(47, 19, 'withdrawal', 'Withdrawal Result Notification',
 'Dear {userUid}, your withdrawal request of {money} USD has been reviewed. Result: {status}. Please contact support if you have questions.',
 'en-US', '', NOW(), NOW()),

-- ----------------------------------------------------------------
-- 16. login (template_id=20)
--     来源: blade-auth BladeUserDetailsServiceImpl.sendLoginMsg()
--     参数: userUid
-- ----------------------------------------------------------------
(31, 20, 'login', '登入通知',
 '您的帳號 {userUid} 剛剛成功登入，若非本人操作請立即修改密碼保護帳號安全。',
 'zh-TW', '', NOW(), NOW()),

(32, 20, 'login', '登录通知',
 '您的账户 {userUid} 刚刚成功登录，若非本人操作请立即修改密码保护账户安全。',
 'zh-CN', '', NOW(), NOW()),

(48, 20, 'login', 'Login Notification',
 'Your account {userUid} just logged in successfully. If this was not you, please change your password immediately to secure your account.',
 'en-US', '', NOW(), NOW());
