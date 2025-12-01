use `blade-message`;

-- 初始化 blade-message 模版
INSERT INTO blade_message_template(id, code, `type`, title, content, grade, `language`, send_switch, is_save, remark, create_time)
VALUES(1, 'stellux-test', '1', '消息发送测试', '消息发送测试', '10', 'en-US', 1, 1, '消息发送测试', '2024-09-20 15:31:30');
INSERT INTO blade_message_template(id, code, `type`, title, content, grade, `language`, send_switch, is_save, remark, create_time)
VALUES(2, 'msg-kyc-auth', '1', 'KYC状态提醒', '[account={account}] 您的实名认证{结果}', '10', 'en-US', 1, 1, '', '2024-09-23 11:34:07');
INSERT INTO blade_message_template(id, code, `type`, title, content, grade, `language`, send_switch, is_save, remark, create_time)
VALUES(3, 'msg-account-status', '1', '交易账户状态提醒', '您的账户 [accountId={accountId}] 已 [status={status}]。', '10', 'en-US', 1, 1, '', '2024-09-23 11:35:42');
INSERT INTO blade_message_template(id, code, `type`, title, content, grade, `language`, send_switch, is_save, remark, create_time)
VALUES(4, 'msg-account-money-change', '1', '账户资⾦变动提醒', '您的账户 [accountId={accountId}] 已 [type={type}] [money={money}]USD。', '10', 'zh-CN', 0, 1, '', '2024-09-23 11:37:11');
INSERT INTO blade_message_template(id, code, `type`, title, content, grade, `language`, send_switch, is_save, remark, create_time)
VALUES(5, 'msg-order-create', '1', '订单创建提醒', '您已成功创建订单 [orderId={orderId}]', '10', 'en-US', 0, 1, '', '2024-09-23 11:38:19');
INSERT INTO blade_message_template(id, code, `type`, title, content, grade, `language`, send_switch, is_save, remark, create_time)
VALUES(6, 'msg-margin-listener', '1', 'Margin Tips', 'Your account position has reached the margin call ratio/forced liquidation ratio', '10', 'en-US', 1, 1, '', '2024-09-23 11:39:01');
INSERT INTO blade_message_template(id, code, `type`, title, content, grade, `language`, send_switch, is_save, remark, create_time)
VALUES(7, 'msg-kyc-examine', '1', 'KYC审核提醒', '您有新的审核任务需要审核', '10', 'en-US', 1, 1, '', '2024-09-23 11:42:22');
INSERT INTO blade_message_template(id, code, `type`, title, content, grade, `language`, send_switch, is_save, remark, create_time)
VALUES(8, 'msg-recharge-cashout-examine', '1', '出⼊⾦审核提醒', '您有新的出⼊⾦任务需要审核', '10', 'en-US', 1, 1, '', '2024-09-23 11:42:47');
INSERT INTO blade_message_template(id, code, `type`, title, content, grade, `language`, send_switch, is_save, remark, create_time)
VALUES(9, 'msg-client-margin', '1', 'Position alert', 'Your account [account={account}] position has reached [type={type}] ratio', '10', 'en-US', 1, 1, '', '2024-09-23 11:43:29');
INSERT INTO blade_message_template(id, code, `type`, title, content, grade, `language`, send_switch, is_save, remark, create_time)
VALUES(10, 'msg-order-trade', '1', 'Order Completed', 'Order [symbol={symbol}] [tradeVolume={tradeVolume}] [tradeDirection={tradeDirection}] Lot successful', '10', 'en-US', 1, 1, '', '2024-09-26 16:12:35');
INSERT INTO blade_message_template(id, code, `type`, title, content, grade, `language`, send_switch, is_save, remark, create_time)
VALUES(11, 'msg-client-margin', '1', '保证金变更提醒', 'Your account [account={account}] position has reached {type} ratio', '10', 'zh-CN', 1, 1, '', '2024-11-11 10:48:31');
