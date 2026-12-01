# SQL 执行索引

**新部署统一从 [deploy/database](../database/README.md) 初始化，不按文件名遍历执行本目录。** 当前 OrbStack 的最终结构与基础数据已经整理为一套基线，开发、测试和生产 Compose 使用相同入口。

| 类别 | 文件 | 自动初始化 |
|---|---|---|
| 当前完整基线 | `../database/baseline/00-databases.sql`、`10-schema.sql`、`20-seed.sql` | 由唯一入口按版本执行 |
| 权限修复增量 | `20261201_admin_manager_menu_links.sql` | 已登记版本；清理已记录的失效关联，并保证 admin/manager 的有效数据源菜单关联 |
| 基线之后的增量 | 仅 `../database/migrations.tsv` 登记的文件 | 按校验值与版本记录执行 |
| 已纳入基线的结构补丁 | `payment_safety_20261130.sql`、`abook_hedge_migration.sql`、`listener_cache_sync_outbox.sql`、`trade_fee_settlement.sql`、`account_group_commission_policy.sql`、`activity_first_deposit_schema_20261130.sql`、`dev_schema_gaps_20261130.sql`、`20261130_kline_repair.sql`、`20261130_mt5_history.sql` 等 | 不再作为新库补丁链重复导入 |
| 环境数据修补 | `quote_continuity_20261201.sql`、`mt5_gold_quote_filter_20261130.sql`、`mt5_symbol_mapping_20261130.sql`、`ensure_demo_customer_group.sql`、`retire_obsolete_market_job_20261130.sql` 等 | 不自动执行；当前实际配置已由数据基线保存 |
| 历史建库/混合变更 | `create_payment.sql`、`vts_update.sql`、`vts_forex_config_data.sql`、`vts_index.sql`、`vts_mysql_id_auto.sql`、`auth.sql` 等 | 留作历史追溯与明确的旧版本升级参考 |
| 清理/纠正业务记录 | `vts_clear_trade.sql`、`oder_userid_update.sql`、旧 release 的 clear 脚本等 | 禁止加入自动初始化 |

未列出的文件默认不自动执行。旧 `docs/sql/mysql/bladex-saber-mysql.sql` 与 `bladex-sword-mysql.sql` 含重复建表、删表及旧种子记录，已从当前 Compose 初始化链移除，不删除历史文件。

已有数据卷先运行只读审计，结构一致后登记版本，再运行增量。不能用重新执行旧初始化 SQL 来升级已有数据库。
