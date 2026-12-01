# K 线结构与日历升级

数据库时间戳仍为 UTC 毫秒。未被历史计划接管的品种保持原约定：分钟、小时、日柱使用原固定边界，周/月使用 UTC+8，所有品种均以所属交易时区的周日 00:00 为周起点。周/月直接从 M1 聚合，避免用 UTC 日柱跨越 UTC+8 周/月边界时丢失或多算边缘八小时。已接管品种始终使用持久化计划的 calendar-zone，其周/月继续依赖日柱。

## 已有环境

停止 trade-market 写入，备份数据库，再按顺序执行：

1. `deploy/sql/20261130_kline_repair.sql`
2. `deploy/sql/20261130_mt5_history.sql`
3. `deploy/sql/20261201_kline_legacy_calendar.sql`
4. `deploy/sql/20261201_kline_tick_bounds.sql`（新增首末 tick 时间和本地派生标记，兼容已有数据）

5. `deploy/sql/20261201_kline_sunday_week.sql`

升级按上述顺序执行，第五份也已登记在 `deploy/database/migrations.tsv`。第五份可重复执行。第一份遇到重复业务键时会失败，保留原始数据，必须人工核对后再发布。即使关闭 MT5 历史采集，实时写入仍需要这些结构，不能跳过前两份迁移。

第三份仅处理没有历史计划的品种：将误生成的 UTC 周/月桶逐行保存在 `market_kline_calendar_archive`，核对归档内容后从在线表移除，再从已有 M1 重建缺失的 UTC+8 周/月桶。原有合法 UTC+8 桶不被此脚本覆盖，M1 不变，已接管品种不变。没有 M1 的旧 UTC 桶只归档，不通过平移时间戳伪造新桶；需要保留其查询能力时应先补齐原始分钟数据。重建结果不代表上游完整历史覆盖。

校验：未接管品种不能再有 00:00 UTC 起点的周/月桶；检查归档行数、M1 数量和周/月边界 OHLC。恢复服务后检查实时 M1、5 分钟与日线持续更新。服务启动会检查必要结构及未迁移的 UTC 周/月桶，避免上线后才持续丢失分钟写入。

第五份迁移将错位 W1 的业务键、OHLC 及来源覆盖信息归档到 `market_kline_calendar_archive`，从原始分钟按周日分组重建。仅对来源游标已覆盖的完整周或当前周已覆盖的部分写入确认标记。没有历史计划的周使用 UTC+8。使用命名时区的计划需要 MySQL 时区数据。跨夏令时的周分别换算两个周日零点。

新建 Docker 环境已通过两个 `20-vts-seed.sh` 入口按此顺序执行迁移。已有持久化 MySQL 卷不会重跑初始化，仍需上述升级步骤。

## 暂停历史采集

关闭开关后保留持久化计划及其交易时区。覆盖区间内的历史分钟继续受保护，覆盖区间外的实时分钟与父周期继续聚合。实时聚合排除已确认区间内没有来源证明的旧分钟；实时父周期清除来源覆盖标记，不能被当作已完整确认的日线。恢复采集并追平后，由同一来源重新计算和确认历史父柱。

## 回归验证

```sh
mvn -s .mvn/settings.xml -pl trade-service/trade-market -am \
  -Dtest=QuoteHistoryTest,Mt5HistoryRepairTest,Mt5HistorySourceTest,KlineCronTest,KlineApiTest,KlineRepairTest,KlineWriterTest,KlineSchemaVerifierTest \
  -Dsurefire.failIfNoSpecifiedTests=false test
python3 deploy/tests/test_kline_migrations.py
```

SQL 测试仅使用隔离、无网络、临时数据卷的 MySQL 8.4 容器，自动清理，不接触开发或生产数据库。2026-12-01 在 OrbStack 使用 Vantage 官方 MT5 终端核对券商时间 2026-11-22 开始的一周，36 个品种的开周时刻及 OHLC 均一致。
