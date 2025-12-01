# bladex后台管理

### 初始化数据

##### 一、附件表 【blade_attach】★★
初始化行情源图片、品种图片等信息
```
INSERT INTO blade_attach
(id, tenant_id, link, domain_url, name, original_name, extension, attach_size, create_user, create_dept, create_time, update_user, update_time, status, is_deleted)
VALUES(1805085192863920129, '000000', 'https://file.stellux.io/trade/upload/20240624/40ef2559f8152a1ccf8e72daa517d0c8.png', 'https://file.stellux.io/trade', 'upload/20240624/40ef2559f8152a1ccf8e72daa517d0c8.png', '火币.png', 'png', 4451, 1123598821738675201, 1123598813738675201, '2024-06-24 11:47:01', 1123598821738675201, '2024-06-24 11:47:01', 1, 0);
INSERT INTO blade_attach
(id, tenant_id, link, domain_url, name, original_name, extension, attach_size, create_user, create_dept, create_time, update_user, update_time, status, is_deleted)
VALUES(1805085265559597058, '000000', 'https://file.stellux.io/trade/upload/20240624/8d3ab4e304b48b50f8bd2003b290b3eb.png', 'https://file.stellux.io/trade', 'upload/20240624/8d3ab4e304b48b50f8bd2003b290b3eb.png', '币安.png', 'png', 6932, 1123598821738675201, 1123598813738675201, '2024-06-24 11:47:19', 1123598821738675201, '2024-06-24 11:47:19', 1, 0);
```

##### 二、客户端表【blade_client】★★★
初始化客户端请求的携带Authorization的配置信息
```
INSERT INTO blade_client
(id, client_id, client_secret, resource_ids, `scope`, authorized_grant_types, web_server_redirect_uri, authorities, access_token_validity, refresh_token_validity, additional_information, autoapprove, create_user, create_dept, create_time, update_user, update_time, status, is_deleted)
VALUES(1792468064583819266, 'WpTrader-manager', 'wp_trader_manager_secret', '', 'all', 'refresh_token,captcha,password', 'http://localhost:1888', '', 259200, 604800, NULL, '', 1123598821738675201, 1123598813738675201, '2024-05-20 16:11:04', 1123598821738675201, '2024-12-31 14:16:27', 1, 0);
INSERT INTO blade_client
(id, client_id, client_secret, resource_ids, `scope`, authorized_grant_types, web_server_redirect_uri, authorities, access_token_validity, refresh_token_validity, additional_information, autoapprove, create_user, create_dept, create_time, update_user, update_time, status, is_deleted)
VALUES(1803253458760445954, 'WpTrader-client', 'wp_trader_client_secret', '', 'all', 'refresh_token,password,captcha', 'http://localhost:1888', '', 259200, 604800, NULL, '', 1123598821738675201, 1123598813738675201, '2024-06-19 10:28:22', 1123598821738675201, '2024-12-31 14:16:51', 1, 0);
```

##### 三、国家信息表【blade_country】★★★
初始化国家代码相关信息