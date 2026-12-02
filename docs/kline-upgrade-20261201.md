# K 线结构与日历

数据库时间戳仍为 UTC 毫秒。未被历史计划接管的品种保持原约定：分钟、小时、日柱使用原固定边界，周/月使用 UTC+8，所有品种均以所属交易时区的周日 00:00 为周起点。周/月直接从 M1 聚合，避免用 UTC 日柱跨越 UTC+8 周/月边界时丢失或多算边缘八小时。已接管品种始终使用持久化计划的 calendar-zone，其周/月继续依赖日柱。

## 新环境初始化

新库通过[数据库基线](../deploy/database/README.md)加载 K 线写锁、归档、进度表和时间字段。行情历史初始化为空。启动 trade-market 时会检查必需字段，以及未被历史计划接管的品种是否存在错误的 UTC 周/月桶。

## 暂停历史采集

关闭开关后保留持久化计划及其交易时区。覆盖区间内的历史分钟继续受保护，覆盖区间外的实时分钟与父周期继续聚合。实时聚合排除已确认区间内没有来源证明的旧分钟；实时父周期清除来源覆盖标记，不能被当作已完整确认的日线。恢复采集并追平后，由同一来源重新计算和确认历史父柱。

## 回归验证

```sh
mvn -s .mvn/settings.xml -pl trade-service/trade-market -am \
  -Dtest=QuoteHistoryTest,Mt5HistoryRepairTest,Mt5HistorySourceTest,KlineCronTest,KlineApiTest,KlineRepairTest,KlineWriterTest,KlineSchemaVerifierTest \
  -Dsurefire.failIfNoSpecifiedTests=false test
python3 deploy/tests/test_database_bootstrap.py
```

数据库基线测试使用隔离、无网络、临时数据卷的 MySQL 8.0 容器，自动清理，不接触开发或生产数据库。2026-12-01 在 OrbStack 使用 Vantage 官方 MT5 终端核对券商时间 2026-11-22 开始的一周，36 个品种的开周时刻及 OHLC 均一致。
