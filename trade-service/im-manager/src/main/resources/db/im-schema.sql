CREATE TABLE IF NOT EXISTS im_session (
  id CHAR(36) PRIMARY KEY,
  tenant VARCHAR(32) NOT NULL,
  brand VARCHAR(32) NOT NULL DEFAULT 'default',
  kind VARCHAR(12) NOT NULL,
  customer VARCHAR(96) NOT NULL,
  peer VARCHAR(96),
  active_key VARCHAR(196),
  state VARCHAR(16) NOT NULL,
  agent VARCHAR(96),
  language VARCHAR(12) NOT NULL,
  version INT NOT NULL DEFAULT 0,
  seq BIGINT NOT NULL DEFAULT 0,
  reason VARCHAR(64),
  agent_seen_at BIGINT,
  updated_at BIGINT NOT NULL,
  UNIQUE KEY im_active (tenant,brand,active_key),
  KEY im_queue (tenant,brand,state,updated_at),
  KEY im_customer (tenant,customer,updated_at),
  KEY im_peer (tenant,peer,updated_at)
);
CREATE TABLE IF NOT EXISTS im_message (
  session_id CHAR(36) NOT NULL,
  seq BIGINT NOT NULL,
  author VARCHAR(96) NOT NULL,
  kind VARCHAR(16) NOT NULL,
  client_id VARCHAR(64) NOT NULL,
  body TEXT NOT NULL,
  created_at BIGINT NOT NULL,
  PRIMARY KEY (session_id,seq),
  UNIQUE KEY im_retry (session_id,author,client_id)
);
CREATE TABLE IF NOT EXISTS im_reader (
  session_id CHAR(36) NOT NULL,
  actor VARCHAR(96) NOT NULL,
  read_seq BIGINT NOT NULL,
  PRIMARY KEY (session_id,actor)
);
CREATE TABLE IF NOT EXISTS im_guest (
  digest CHAR(64) PRIMARY KEY,
  tenant VARCHAR(32) NOT NULL,
  brand VARCHAR(32) NOT NULL DEFAULT 'default',
  identity_id CHAR(36) NOT NULL,
  expires_at BIGINT NOT NULL,
  KEY im_guest_expiry (expires_at)
);
CREATE TABLE IF NOT EXISTS im_work (
  id CHAR(36) PRIMARY KEY,
  session_id CHAR(36) NOT NULL,
  kind VARCHAR(12) NOT NULL,
  seq BIGINT NOT NULL,
  version INT NOT NULL,
  available_at BIGINT NOT NULL,
  lease CHAR(36),
  UNIQUE KEY im_work_once (session_id,kind,seq),
  KEY im_work_due (kind,available_at)
);
CREATE TABLE IF NOT EXISTS im_faq (
  id CHAR(36) PRIMARY KEY,
  tenant VARCHAR(32) NOT NULL,
  brand VARCHAR(32) NOT NULL DEFAULT 'default',
  language VARCHAR(12) NOT NULL,
  question VARCHAR(255) NOT NULL,
  answer TEXT NOT NULL,
  revision INT NOT NULL DEFAULT 1,
  published BOOLEAN NOT NULL DEFAULT TRUE,
  KEY im_faq_language (tenant,brand,language,published)
);
CREATE TABLE IF NOT EXISTS im_invite (
  digest CHAR(64) PRIMARY KEY,
  tenant VARCHAR(32) NOT NULL,
  brand VARCHAR(32) NOT NULL DEFAULT 'default',
  inviter VARCHAR(96) NOT NULL,
  expires_at BIGINT NOT NULL,
  KEY im_invite_expiry (expires_at)
);
CREATE TABLE IF NOT EXISTS im_block (
  tenant VARCHAR(32) NOT NULL,
  actor VARCHAR(96) NOT NULL,
  peer VARCHAR(96) NOT NULL,
  PRIMARY KEY (tenant,actor,peer)
);
CREATE TABLE IF NOT EXISTS im_quota (
  quota_key VARCHAR(128) NOT NULL,
  minute_id BIGINT NOT NULL,
  hits INT NOT NULL,
  PRIMARY KEY(quota_key,minute_id),
  KEY im_quota_expiry(minute_id)
);

CREATE TABLE IF NOT EXISTS im_brand (
  tenant VARCHAR(32) NOT NULL,
  brand VARCHAR(32) NOT NULL,
  ai_enabled BOOLEAN NOT NULL,
  PRIMARY KEY(tenant,brand)
);
CREATE TABLE IF NOT EXISTS im_queue_agent (
  tenant VARCHAR(32) NOT NULL,
  brand VARCHAR(32) NOT NULL,
  actor VARCHAR(96) NOT NULL,
  PRIMARY KEY(tenant,brand,actor)
);

CREATE TABLE IF NOT EXISTS im_attachment (
  session_id CHAR(36) NOT NULL,
  seq BIGINT NOT NULL,
  filename VARCHAR(255) NOT NULL,
  media_type VARCHAR(64) NOT NULL,
  file_size INT NOT NULL,
  sha256 CHAR(64) NOT NULL,
  content MEDIUMBLOB NOT NULL,
  PRIMARY KEY (session_id,seq),
  FOREIGN KEY (session_id,seq) REFERENCES im_message(session_id,seq) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS im_transcript (
  session_id CHAR(36) NOT NULL,
  seq BIGINT NOT NULL,
  transcript MEDIUMTEXT,
  failure VARCHAR(32),
  lease CHAR(36),
  available_at BIGINT NOT NULL,
  PRIMARY KEY (session_id,seq),
  FOREIGN KEY (session_id,seq) REFERENCES im_attachment(session_id,seq) ON DELETE CASCADE
);

-- Tracks bounded, retryable extraction from closed support transcripts.
CREATE TABLE IF NOT EXISTS im_knowledge_history (
  session_id CHAR(36) PRIMARY KEY,
  after_seq BIGINT NOT NULL
);
