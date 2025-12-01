
SHOW TRIGGERS;
DROP TRIGGER blade_user_after_insert;
DROP TRIGGER blade_user_after_update;


CREATE TRIGGER `blade_user_after_insert` AFTER INSERT ON `blade_user` FOR EACH ROW BEGIN
    -- 避免同步普通用户（角色 role_id=1792377441658871810）
    IF NEW.role_id = 1792377441658871810 THEN
        INSERT INTO hk_agent.agent_users (
            id,
            user_type,
            user_uid,
            password,
            user_name,
            email,
            phone_area_code,
            phone,
            create_time,
            is_deleted
        )
        VALUES (
            NEW.id,
            CASE
                WHEN NEW.user_type = 4 THEN 2
                WHEN NEW.user_type = 5 THEN 1
                ELSE 1
            END,
            NEW.account,
            NEW.password,
            COALESCE(REPLACE(NEW.real_name, '•', ''), REPLACE(NEW.name, '•', '')), -- 去除•
            NEW.email,
            NEW.phone_area_code,
            NEW.phone,
            COALESCE(NEW.create_time, NOW()),  -- 默认当前时间
            COALESCE(NEW.is_deleted, 0)
        )
        ON DUPLICATE KEY UPDATE
            user_type = CASE
                            WHEN NEW.user_type = 4 THEN 2
                            WHEN NEW.user_type = 5 THEN 1
                            ELSE 1
                        END,
            user_uid = NEW.account,
            password = NEW.password,
            user_name = COALESCE(REPLACE(NEW.real_name, '•', ''), REPLACE(NEW.name, '•', '')), -- 去除•号
            email = NEW.email,
            phone_area_code = NEW.phone_area_code,
            phone = NEW.phone,
            is_deleted = COALESCE(NEW.is_deleted, 0);
    END IF;
END;

CREATE TRIGGER `blade_user_after_update` AFTER UPDATE ON `blade_user` FOR EACH ROW BEGIN
    -- 检查特定字段是否被更新
    IF COALESCE(OLD.account, '') <> COALESCE(NEW.account, '') OR
       COALESCE(OLD.real_name, '') <> COALESCE(NEW.real_name, '') OR
       COALESCE(OLD.email, '') <> COALESCE(NEW.email, '') OR
       COALESCE(OLD.phone, '') <> COALESCE(NEW.phone, '') OR
       COALESCE(OLD.role_id, '') <> COALESCE(NEW.role_id, '') THEN

        IF NEW.role_id = 1792377441658871810 THEN
            INSERT INTO hk_agent.agent_users (
                id,
                user_uid,
                user_name,
                email,
                phone,
                create_time,
                update_time
            ) VALUES (
                NEW.id,
                NEW.account,
                COALESCE(REPLACE(NEW.real_name, '•', ''), REPLACE(NEW.name, '•', '')), -- 去除•
                NEW.email,
                NEW.phone,
                NEW.create_time,
                NOW()
            )
            ON DUPLICATE KEY UPDATE

                user_uid = NEW.account,
                user_name = COALESCE(REPLACE(NEW.real_name, '•', ''), REPLACE(NEW.name, '•', '')), -- 去除•号
                email = NEW.email,
                phone = NEW.phone,
                update_time = NOW();
        END IF;
    END IF;
END;


UPDATE agent_users
SET user_name = REPLACE(user_name, '•', '')
WHERE user_name LIKE '%•%';




INSERT INTO test_agent.agent_users (
    id,
    level_id,
    level_name,
    user_type,
    user_uid,
    `password`,
    user_name,   -- 保留原字段（去除•后的全名）
    last_name,    -- 新增字段：•前的姓
    first_name,   -- 新增字段：•后的名
    email,
    phone_area_code,
    phone,
    create_time,
    is_deleted
)
SELECT
    id,
    NULL AS level_id,       -- 根据需要填充
    NULL AS level_name,     -- 根据需要填充
    1 AS user_type,         -- 默认设置为 1（可调整）
    account AS user_uid,
    `password`,
    -- user_name 保持原逻辑：去除•后的全名
    REPLACE(COALESCE(real_name, name), '•', '') AS user_name,
    -- last_name 和 first_name 按•拆分
    SUBSTRING_INDEX(COALESCE(real_name, name), '•', 1) AS last_name,
    SUBSTRING_INDEX(COALESCE(real_name, name), '•', -1) AS first_name,
    email,
    phone_area_code,
    phone,
    create_time,
    is_deleted
FROM
    blade_user;
