# 部署 SQL

新建环境使用 [数据库基线](../database/README.md)。开发、测试和生产共用同一初始化入口，[迁移清单](../database/migrations.tsv) 指定自动执行的 SQL、顺序和校验值。已有数据卷按版本升级。

| 用途 | 入口 |
|---|---|
| 新库表结构、基础配置、私密字段注入 | [基线与部署说明](../database/README.md) |
| 历史 K 线升级及回归测试 | [K 线升级步骤](../../docs/kline-upgrade-20261201.md) |
| 已有环境切换 Vantage 合约、交易时段或上架美股 | 本目录的三个 `*_opt_in.sql`，按目标环境选择执行 |
| 支付渠道、收款测试资源与图标 | [支付接入说明](../../docs/cregis-integration.md)、[图标同步工具](../minio_upload_icons.py) |
| 其他专项运维 | 账户组佣金、费用结算、品种排序及视图、交易时段与节假日、OneZero 数据源、带单评级等脚本按需执行 |
| Nacos 使用独立 MySQL 存储 | [Nacos 2.3.2 建表脚本](../release-1.1.0/sql/create_nacos_2.3.2.sql) |

已退役的旧建库、清库和一次性数据纠正脚本可在 Git 历史中查询。
