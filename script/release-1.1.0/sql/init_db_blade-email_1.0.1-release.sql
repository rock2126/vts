use `blade-email`;

-- 初始化 blade-email 模版
INSERT INTO blade_email_template(id, tenant_id, code, name, remark, content, `language`, send_switch, create_user, create_dept, create_time, update_time, update_user, status, is_deleted)
VALUES(1, '000000', 'email-validate-code', '[Stellux] 邮箱验证码', '邮箱验证码', '验证码：${code}，5分钟内有效！', 'en-US', 1, 1123598821738675201, 1123598813738675201, '2024-06-12 09:23:46', '2024-11-11 14:58:08', 1123598821738675201, 1, 0);
INSERT INTO blade_email_template(id, tenant_id, code, name, remark, content, `language`, send_switch, create_user, create_dept, create_time, update_time, update_user, status, is_deleted)
VALUES(2, '000000', 'email-register-success', '[stellux] ⽤户注册成功', '⽤户注册成功', '${account} ⽤户注册成功', 'en-US', 1, 1123598821738675201, 1123598813738675201, '2024-09-23 11:24:25', '2024-11-11 14:58:02', 1123598821738675201, 1, 0);
INSERT INTO blade_email_template(id, tenant_id, code, name, remark, content, `language`, send_switch, create_user, create_dept, create_time, update_time, update_user, status, is_deleted)
VALUES(3, '000000', 'email-edit-password', '[stellux] ⽤户修改密码', '⽤户修改密码', '${account} ⽤户修改密码', 'en-US', 1, 1123598821738675201, 1123598813738675201, '2024-09-23 11:25:37', '2024-11-11 14:57:56', 1123598821738675201, 1, 0);
INSERT INTO blade_email_template(id, tenant_id, code, name, remark, content, `language`, send_switch, create_user, create_dept, create_time, update_time, update_user, status, is_deleted)
VALUES(4, '000000', 'email-bankcard-change', '[stellux] ⽤户银⾏卡变更', '⽤户银⾏卡变更', '${account} ⽤户银⾏卡变更', 'en-US', 1, 1123598821738675201, 1123598813738675201, '2024-09-23 11:27:18', '2024-11-11 14:57:50', 1123598821738675201, 1, 0);
