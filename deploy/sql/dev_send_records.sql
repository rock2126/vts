CREATE TABLE IF NOT EXISTS blade_email_send_records (
  id BIGINT NOT NULL PRIMARY KEY,
  title VARCHAR(512),
  content LONGTEXT,
  business_line TEXT,
  account_group_id TEXT,
  user_uid LONGTEXT,
  recipient_type INT,
  send_type INT,
  status INT,
  send_channel TEXT,
  scheduled_time DATETIME,
  immediate_send INT,
  create_user BIGINT,
  create_time DATETIME,
  update_time DATETIME,
  update_user BIGINT,
  is_deleted INT DEFAULT 0,
  KEY idx_dispatch (status, immediate_send, scheduled_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS blade_message_send_records LIKE blade_email_send_records;
