
# Explicit account-group × symbol commission policies and daily inventory settlement schema.
run_mysql bladex < /opt/vts-sql/trade_fee_settlement.sql
run_mysql bladex < /opt/vts-sql/account_group_commission_policy.sql

# Required for realtime K-line writes even when external history ingestion is disabled.
run_mysql bladex < /opt/vts-sql/20261130_kline_repair.sql
run_mysql bladex < /opt/vts-sql/20261130_mt5_history.sql
run_mysql bladex < /opt/vts-sql/20261201_kline_legacy_calendar.sql
run_mysql bladex < /opt/vts-sql/20261201_kline_tick_bounds.sql
