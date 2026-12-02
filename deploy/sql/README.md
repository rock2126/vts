# 部署 SQL

新建环境使用 [数据库基线](../database/README.md)。开发、测试和生产共用同一初始化入口，[迁移清单](../database/migrations.tsv) 指定自动执行的 SQL、顺序和校验值。已有数据卷按版本升级。

| 用途 | 入口 |
|---|---|
| 新库表结构、基础配置、私密字段注入 | [基线与部署说明](../database/README.md) |
| 历史 K 线升级及回归测试 | [K 线升级步骤](../../docs/kline-upgrade-20261201.md) |
| 已有环境切换 Vantage 合约、交易时段或上架美股 | 本目录的三个 `*_opt_in.sql`。美股和 GER40 脚本使用业务命名迁移前的表名，适用于仍使用旧表名的环境 |
| 支付渠道配置与图标同步 | [支付接入说明](../../docs/cregis-integration.md)、[图标同步工具](../minio_upload_icons.py) |
| 其他专项运维 | 交易时段与节假日、OneZero 行情源、带单评级等脚本按需执行 |
| Nacos 使用独立 MySQL 存储 | [Nacos 2.3.2 建表脚本](../release-1.1.0/sql/create_nacos_2.3.2.sql) |

OrbStack 库和 v9 基线均无 `follow_lead_rating` 表。`trade-social` 的带单评级实体仍映射到该表，启用时使用 `follow_lead_rating.sql` 建表。

品种排序与视图、费用结算、支付幂等及 Cregis 字段已纳入结构基线。账户组佣金、本机银行汇率、收款资源和 TRC20 出金设置已纳入配置基线，收款资料通过私密参数注入。新库由统一入口加载这些设置。

如需维护早于兼容清单的旧库，可用 `git show 24ac0ca3:deploy/sql/<文件名>` 查阅退役脚本。
