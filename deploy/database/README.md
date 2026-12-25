# 数据库部署入口

当前版本为 `20261225-orbstack-full-v14`。新库只加载 `baseline/` 中的建库、结构和种子 SQL。两个数据库共有 241 个对象（240 张表和 1 个视图）、3,007 个字段和 10 个 `trade-agent` 同步触发器；70 张配置表初始化 6,350 条记录，170 张运行时表初始化为空。

v14 基于本地 OrbStack `vts-mysql` 对齐并清理了以下内容：

- 纳入 19 张 `agent_*` 表及 10 个同步触发器、14 张 `im_*` 表和 2 张 `trade_corporate_action_*` 表，以及 `xxl_job_log.I_alarm_status_handle` 索引；`follow_follower`、`follow_follower_record` 的 `stop_loss_ratio` 注释与 OrbStack 对齐。
- 合并原 `migrations/` 中的全部一次性增量 SQL（短信渠道 `Twilio`、`msg:im-desk` 与 `corporate-action` 菜单权限、24 条已发布默认 `im_faq`、下线 `binance` 行情源、5 个活跃账户组默认锁仓 `order_mode='20'` 且移除 `usc_mt4_real`、假期规则与 `holidayUpdate` 定时任务、`GER40` 图标路径），并移除 `deploy/` 下已不再使用的 SQL 文件。
- 清理基线中的脏/敏感状态：`admin` 的 `google_status` 重置为 `0`、`google_secret_key` 置空（不新增私密槽位，私密槽位保持 47 个）；排除 `im_faq` 未发布测试草稿；补回 `admin` 的 `blade_user_dept` 关联；移除 `agent_account_group` 中已软删的 `usc_mt4_real`；恢复此前清理 `usc_mt4_real` 时误删的 36 条非美股品种默认 `trade_symbol_conf`（`trade_symbols.symbol_conf_id` 悬空引用归零，合计 336 条）。

## 目录与执行顺序

| 文件 | 用途 |
|---|---|
| `baseline/00-databases.sql` | 两个数据库及字符集 |
| `baseline/10-schema.sql` | 全部表、字段、索引、外键、视图及触发器；不带业务记录 |
| `baseline/20-seed.sql` | 当前基础配置数据，显式列名；由入口在事务中加载 |
| `baseline/manifest.json` | 每个对象、配置表记录数、校验值和版本清单 |
| `reports/orbstack-replay-20261202.json` | v4 空库恢复与 OrbStack 逐表核对结果，包含私密参数核对数量和空表清单 |
| `baseline/private-slots.json` | 运行时私密字段与表、记录的映射，不含字段值 |
| `baseline/secrets.example.json` | 私密参数格式示例，只有占位符 |
| `policy.json` | 哪些表是基础配置，哪些是运行数据；字段脱敏及重置规则 |
| `check-schema.sql` / `schema-check.sha256` | 生产启动前检查必需表、字段约束、索引、外键、视图与触发器；仅查询元数据，允许额外生产字段 |
| `init.sh` / `docker-init.sh` | MySQL 容器首次启动的唯一入口 |
| `manage.py` / `bootstrap.sh` | 主机侧初始化、只读审计、既有库登记工具，仅依赖 Python 标准库与 Docker |

开发、测试和生产 Compose 已接入同一入口。`docs/sql/mysql/20-vts-seed.sh` 与原 `mysql-init/20-vts-seed.sh` 仅作兼容转发。生产使用外部 MySQL 8.0，由一次性 `database-init` 客户端任务先完成 SQL；20 个应用依赖该任务成功完成后才启动，不新增生产 MySQL 服务。

IM 表、客服工作台菜单、默认知识条目、`trade-agent` 表与同步触发器已直接包含在基线中。

## 生产 Compose

数据库地址必须与生产 Nacos 数据源指向同一实例。通过部署环境注入 `VTS_DB_HOST`、`VTS_DB_USER`、`VTS_DB_PASSWORD`；可选参数和私密种子参数见 `../docker-compose/.env.database.prod.example`。密码不写进 Compose。TCP 默认要求 TLS，可通过 `VTS_DB_SSL_MODE` 配置目标服务器支持的模式。

数据库部署账号需要完成建库、建表和种子写入的权限。应用继续使用各自 Nacos 配置的数据库账号，不会自动使用部署账号。

新空库或已登记当前基线的库，设置好参数后执行：

```sh
docker compose --env-file deploy/docker-compose/.env.prod -p vts-prod \
  -f deploy/docker-compose/docker-compose_prod.yml up -d --wait
```

`VTS_DATABASE_ACTION` 默认 `init`：空库加载完整基线（须提供 `VTS_SEED_SECRETS_JSON`），已登记当前版本的库校验回执和结构。非空库缺少当前基线回执时，初始化会退出，不覆盖其数据，应用也不会提前启动。

已有生产库先进行只读兼容性检查：

```sh
docker compose --env-file deploy/docker-compose/.env.prod -p vts-prod \
  -f deploy/docker-compose/docker-compose_prod.yml run --rm --no-deps \
  -e VTS_DATABASE_ACTION=check database-init
```

确认备份和检查结果后，使用 `-e VTS_DATABASE_ACTION=adopt` 执行相同命令，将结构已对齐的库登记到版本管理，保留全部现有配置和业务数据。之后使用正常 `up` 命令即可。不兼容结构、错误校验值或未完成的种子导入会阻止登记，需要先解决对应问题；不能通过 `adopt` 跳过它们。

`check` 不写入持久化表，只校验元数据；`adopt` 仅登记已对齐的当前基线；三种模式复用同一套基线。启动检查工具独立校验，不改变此前结构/数据基线的版本指纹。

如果使用额外的 `.env.database.prod.local` 参数文件，可以增加第二个 `--env-file`；该文件已忽略提交。实际生产参数和私密 JSON 不进入仓库。以上命令假定应用镜像与其他基础设施已就绪。

## 新建数据库：一条命令加载全部 SQL

目标是已经启动的**空 MySQL 8.0 容器**，其 `MYSQL_ROOT_PASSWORD` 环境变量须与实际 root 密码一致。当前 OrbStack 可以作为私密参数来源：

```sh
./deploy/database/bootstrap.sh --container NEW_MYSQL --runtime-source-container vts-mysql
```

结构和公开配置来自已经固定的基线。凭据按 `private-slots.json` 从源库对应记录读取，仅通过内存和标准输入传入目标库，不输出、不另存 SQL 或配置文件。不会复制源库订单、余额、客户资料或日志。源容器不能与目标容器相同。

无法连接原 OrbStack 的环境，应由部署系统通过 `VTS_SEED_SECRETS_JSON` 注入私密参数，然后执行：

```sh
./deploy/database/bootstrap.sh --container NEW_MYSQL
```

JSON 格式见示例；每个槽位的表、主键和列在 `private-slots.json` 中。内容采用数据库存储格式，例如管理员 `password` 槽位需要现有密码摘要，不是明文密码；`conf_info` 槽位为原完整 JSON 字符串。参数不完整时在建表前退出，避免部署到一半才发现缺配置。不要把真实私密参数写进可提交文件。

全新开发/测试 Compose 首次启动也使用这个环境变量自动初始化：

```sh
docker compose --env-file deploy/docker-compose/.env.dev -p vts \
  -f deploy/docker-compose/docker-compose_dev.yml up -d --wait
```

该命令假定应用镜像和其他环境配置已准备好。已有持久化 MySQL 数据卷不会重新运行首次启动脚本。

## 已有数据库：比对后登记，禁止覆盖

只读检查结构和基础配置：

```sh
python3 deploy/database/manage.py audit --container vts-mysql --output /tmp/vts-database-audit.json
```

报告比较字段类型、默认值、可空性、字符序、注释、索引、外键、视图定义和基础数据校验值。退出码 `2` 表示发现差异。私密字段和明确列出的运行状态不参与公开数据校验。

已有库不能直接灌入基线。备份并确认结构比对一致后，可登记为当前版本：

```sh
python3 deploy/database/manage.py adopt --container vts-mysql
```

`adopt` 只登记版本，不重灌基础数据，保留运维后来修改的配置。结构不一致则拒绝登记，可通过审计报告定位差异。完成登记后，后续只需：

```sh
python3 deploy/database/manage.py init --container vts-mysql
```

首次种子数据及版本回执同事务提交。重复执行跳过已完成版本，不覆盖配置；中断后可以恢复。已执行版本的校验值发生变化会退出，不能通过修改旧文件暗中更换基线。版本记录位于 `bladex.vts_deploy_migrations`。

## 数据范围

基础配置使用当前库的实际 ID 和值，包括国家/地区、字典、菜单与权限、OAuth 客户端、系统参数、账户组、品种及费用/交易时间配置、行情源映射、消息模板、支付渠道和任务定义。收款账号、收款人、银行、收款码及备注的非空值通过私密槽位注入。使用 v2/v3 参数文件部署新库时，需要按新版私密槽位清单补齐支付相关参数；原有槽位仍指向原记录。

管理账户初始化 `admin`、`manager` 两条现有记录及各自的部门关联，保留原角色关系；两个账户的密码摘要及非空二次验证密钥分别通过运行时私密参数注入。客户、交易账户、订单、资金流水、日志、行情历史、附件、其他用户、令牌、在线会话、历史补齐游标和任务执行记录均不作为初始记录导入，但保留完整表结构。连接状态、调度时间、自动发现地址及引擎锁状态重置；两个管理账户的个人联系方式、登录轨迹及随登录刷新的修改时间清空。具体范围见 `policy.json` 和清单中的 `inventory`。

视图移除环境相关 `DEFINER`，使用 `SQL SECURITY INVOKER`；业务定义保持一致。自增计数不复制运行期水位，种子主键导入后由 MySQL 继续递增。

## 后续维护

结构或初始配置调整后，从包含全部基线对象的数据库生成新版本。请使用从 v10 初始化且已同步所需配置的隔离容器作为快照源。缺少带单评级表的原 OrbStack 库仍可作为私密参数来源。

`snapshot` 可重新从授权源库生成候选基线，源数据中的私密值会转为运行时参数。新增表必须先在 `policy.json` 明确归类，新增敏感列必须配置保护规则，否则导出中止。快照期间结构变化同样会中止，避免混合两个版本。

```sh
python3 deploy/database/manage.py snapshot --container UPDATED_MYSQL --baseline-version NEW_EXPLICIT_VERSION
python3 deploy/tests/test_database_bootstrap.py
```

回归使用隔离网络、临时数据卷的 MySQL 8.0，覆盖真实首次启动入口、全结构和配置比对、重复执行、事务失败恢复、非空库保护及既有库登记。不会重建运行中的 OrbStack 数据库。
