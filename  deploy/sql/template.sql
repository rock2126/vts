-- 邮箱模版
INSERT INTO blade_email_template(id, tenant_id, code, name, remark, content, `language`, send_switch, create_user, create_dept, create_time, update_time, update_user, status, is_deleted)
VALUES(1800700484839845890, '000000', 'email-validate-code', '[trade] 邮箱验证码', '邮箱验证码', '验证码：${code}，5分钟内有效！', 'zh-CN', 1, 1123598821738675201, 1123598813738675201, '2024-06-12 09:23:46', '2024-09-23 11:24:43', 1123598821738675201, 1, 0);
INSERT INTO blade_email_template(id, tenant_id, code, name, remark, content, `language`, send_switch, create_user, create_dept, create_time, update_time, update_user, status, is_deleted)
VALUES(1838056799053385730, '000000', 'email-register-success', '[trade] ⽤户注册成功', '⽤户注册成功', '${userId} ⽤户注册成功', 'zh-CN', 1, 1123598821738675201, 1123598813738675201, '2024-09-23 11:24:25', '2024-09-23 11:24:25', 1123598821738675201, 1, 0);
INSERT INTO blade_email_template(id, tenant_id, code, name, remark, content, `language`, send_switch, create_user, create_dept, create_time, update_time, update_user, status, is_deleted)
VALUES(1838057101957632001, '000000', 'email-edit-password', '[trade] ⽤户修改密码', '⽤户修改密码', '${userId} ⽤户修改密码', 'zh-CN', 1, 1123598821738675201, 1123598813738675201, '2024-09-23 11:25:37', '2024-09-23 11:25:57', 1123598821738675201, 1, 0);
INSERT INTO blade_email_template(id, tenant_id, code, name, remark, content, `language`, send_switch, create_user, create_dept, create_time, update_time, update_user, status, is_deleted)
VALUES(1838057525917880321, '000000', 'email-bankcard-change', '[trade] ⽤户银⾏卡变更', '⽤户银⾏卡变更', '${userId} ⽤户银⾏卡变更', 'zh-CN', 1, 1123598821738675201, 1123598813738675201, '2024-09-23 11:27:18', '2024-09-23 11:27:18', 1123598821738675201, 1, 0);

-- 消息模版
INSERT INTO blade_message_template(id, code, `type`, title, content, grade, `language`, send_switch, is_save, remark, create_time)
VALUES(1837031806421299202, 'trade-test', '1', '消息发送测试', '消息发送测试', '10', 'zh-CN', 1, 1, '消息发送测试', '2024-09-20 15:31:30');
INSERT INTO blade_message_template(id, code, `type`, title, content, grade, `language`, send_switch, is_save, remark, create_time)
VALUES(1838059243114639361, 'msg-kyc-auth', '1', 'KYC状态提醒', '{account} 您的实名认证成功/失败。', '10', 'zh-CN', 1, 1, '', '2024-09-23 11:34:07');
INSERT INTO blade_message_template(id, code, `type`, title, content, grade, `language`, send_switch, is_save, remark, create_time)
VALUES(1838059641170866177, 'msg-account-status', '1', '交易账户状态提醒', '您的账户 {accountId} 已 {status}。', '10', 'zh-CN', 1, 1, '', '2024-09-23 11:35:42');
INSERT INTO blade_message_template(id, code, `type`, title, content, grade, `language`, send_switch, is_save, remark, create_time)
VALUES(1838060015646715905, 'msg-account-money-change', '1', '账户资⾦变动提醒', '您的账户 {accountId} 已 {type} {money}USD。', '10', 'zh-CN', 1, 1, '', '2024-09-23 11:37:11');
INSERT INTO blade_message_template(id, code, `type`, title, content, grade, `language`, send_switch, is_save, remark, create_time)
VALUES(1838060297529110529, 'msg-order-change', '1', '订单信息提醒', '您的订单 {orderId} 的 {type} 已⽣效。', '10', 'zh-CN', 1, 1, '', '2024-09-23 11:38:19');
INSERT INTO blade_message_template(id, code, `type`, title, content, grade, `language`, send_switch, is_save, remark, create_time)
VALUES(1838060474801369090, 'msg-account-margin', '1', '仓位状态提醒', '您的账户 {accountId} 仓位已经达到追加预付款⽐例/强制平仓⽐例', '10', 'zh-CN', 1, 1, '', '2024-09-23 11:39:01');
INSERT INTO blade_message_template(id, code, `type`, title, content, grade, `language`, send_switch, is_save, remark, create_time)
VALUES(1838061317835501569, 'msg-kyc-examine', '1', 'KYC审核提醒', '您有新的审核任务需要审核', '10', 'zh-CN', 1, 1, '', '2024-09-23 11:42:22');
INSERT INTO blade_message_template(id, code, `type`, title, content, grade, `language`, send_switch, is_save, remark, create_time)
VALUES(1838061423850729474, 'msg-recharge-cashout-examine', '1', '出⼊⾦审核提醒', '您有新的出⼊⾦任务需要审核', '10', 'zh-CN', 1, 1, '', '2024-09-23 11:42:47');
INSERT INTO blade_message_template(id, code, `type`, title, content, grade, `language`, send_switch, is_save, remark, create_time)
VALUES(1838061597700435970, 'msg-client-margin', '1', '客户仓位提醒', '您的客户 {account} 仓位已达到 {type} ⽐例', '10', 'zh-CN', 1, 1, '', '2024-09-23 11:43:29');
