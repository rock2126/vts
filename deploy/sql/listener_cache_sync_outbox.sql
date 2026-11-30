-- Apply before deploying trade-core. Intent is committed with the trading transaction.
CREATE TABLE IF NOT EXISTS trade_listener_cache_sync (
  bag_order_id bigint NOT NULL PRIMARY KEY,
  payload text NOT NULL,
  version bigint NOT NULL DEFAULT 1,
  attempts int NOT NULL DEFAULT 0,
  available_at timestamp(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
  lease_until timestamp(3) NULL,
  claim_token varchar(36) NULL,
  KEY idx_listener_sync_ready (available_at, lease_until)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Listener持仓缓存同步待办，成功后删除，失败重试';
