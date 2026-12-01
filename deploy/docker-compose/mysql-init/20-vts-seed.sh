#!/bin/sh
set -eu

run_mysql() {
  MYSQL_PWD="$MYSQL_ROOT_PASSWORD" mysql --protocol=socket -uroot --default-character-set=utf8mb4 "$@"
}

for source in \
  /opt/vts-release-sql/create_blade-develop_1.0.1-release.sql \
  /opt/vts-release-sql/create_blade-email_1.0.1-release.sql \
  /opt/vts-release-sql/create_blade-log_1.0.1-release.sql \
  /opt/vts-release-sql/create_blade-message_1.0.1-release.sql \
  /opt/vts-release-sql/create_blade-resource_1.0.1-release.sql \
  /opt/vts-release-sql/create_license-admin_1.0.1-release.sql \
  /opt/vts-release-sql/create_license-client_1.0.1-release.sql \
  /opt/vts-release-sql/create_trade-market_1.0.1-release.sql \
  /opt/vts-release-sql/create_trade-websocket_1.0.1-release.sql; do
  database=$(basename "$source" | sed -E 's/^create_(.*)_1\..*\.sql$/\1/')
  sed -e '/^CREATE database /Id' -e '/^DROP TABLE IF EXISTS/d' \
    -e 's/CREATE TABLE /CREATE TABLE IF NOT EXISTS /g' \
    -e "s/use \`$database\`;/use \`bladex\`; /" "$source" | run_mysql
done

for source in \
  /opt/vts-release-sql/init_db_blade-email_1.0.1-release.sql \
  /opt/vts-release-sql/init_db_blade-message_1.0.1-release.sql \
  /opt/vts-release-sql/init_db_blade-resource_1.0.1.release.sql \
  /opt/vts-release-sql/init_db_trade-market_1.0.1-release.sql; do
  sed -e 's/use `[^`]*`;/use `bladex`;/g' \
    -e 's/^INSERT INTO /INSERT IGNORE INTO /' \
    "$source" | run_mysql
done

awk 'BEGIN{OFS=""} /^INSERT INTO /{sub(/^INSERT INTO /,"INSERT IGNORE INTO "); if ($0 !~ /;[[:space:]]*$/) $0=$0 ";"} {print}' \
  /opt/vts-release-sql/init_table_symbol_1.0.1-release.sql | sed 's/use `[^`]*`;/use `bladex`;/' | run_mysql

run_mysql bladex < /opt/vts-sql/blade_message_template_language.sql

{
  echo 'CREATE TEMPORARY TABLE market_seed LIKE market_symbol;'
  echo 'ALTER TABLE market_seed MODIFY id BIGINT NOT NULL AUTO_INCREMENT;'
  sed -n '/^INSERT INTO market_symbol$/,/;$/p' /opt/vts-sql/vts_forex_config_data.sql | sed '1s/market_symbol/market_seed/'
  cat <<'SQL'
INSERT INTO market_symbol(id,data_source_code,symbol,name,base_currency,quote_currency,price_precision,status)
SELECT (SELECT COALESCE(MAX(id),0) FROM market_symbol)+ROW_NUMBER() OVER(ORDER BY s.id),s.data_source_code,s.symbol,s.name,s.base_currency,s.quote_currency,s.price_precision,s.status
FROM market_seed s WHERE NOT EXISTS (SELECT 1 FROM market_symbol m WHERE m.data_source_code=s.data_source_code AND m.symbol=s.symbol);
SQL
} | run_mysql bladex

# Payment safety schema (idempotent; no channel credentials or exchange rates).
run_mysql bladex < /opt/vts-sql/payment_safety_20261130.sql

# Required by OrdersEntity for all accounts, including demo B-Book orders.
run_mysql bladex < /opt/vts-sql/abook_hedge_migration.sql

# Listener cache synchronization intent, committed with the trade.
run_mysql bladex < /opt/vts-sql/listener_cache_sync_outbox.sql

# Explicit account-group × symbol commission policies and daily inventory settlement schema.
run_mysql bladex < /opt/vts-sql/trade_fee_settlement.sql
run_mysql bladex < /opt/vts-sql/account_group_commission_policy.sql

# Required for realtime K-line writes even when external history ingestion is disabled.
run_mysql bladex < /opt/vts-sql/20261130_kline_repair.sql
run_mysql bladex < /opt/vts-sql/20261130_mt5_history.sql
run_mysql bladex < /opt/vts-sql/20261201_kline_legacy_calendar.sql
run_mysql bladex < /opt/vts-sql/20261201_kline_tick_bounds.sql
