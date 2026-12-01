# OrbStack 数据库比对与初始化整理（2026-12-01）

先只读比对运行中的 `vts-mysql`；随后按授权修复角色菜单关联，以修复后的实际库为 v2 基线。全新验证库使用 MySQL 8.0、隔离网络和临时数据卷。

## 完整覆盖

- 两个数据库：`bladex`、`xxl-job-v2.4.1`。
- 198 张表、1 个视图；2572 个表字段、16 个视图列。
- 367 个索引，包含 444 个索引组成项；57 个外键列关系。
- 65 张基础配置表，5838 条记录；包含 `admin`、`manager` 两个管理账户及其部门关联。
- 字段类型、默认值、可空性、字符序、注释、索引、外键、视图定义和公开基础数据均进行逐项比对。
- 表结构保留运行表；客户、交易与日志等数据不复制到新环境。表级源记录数和初始化记录数分别列在 `baseline/manifest.json` 的 `inventory` 中。

## 旧入口的问题

- 同时执行 Saber/Sword 两套包含重复 DROP/CREATE 的旧脚本，空库回放中途报错。
- 初始化片段出现缺失函数/不完整入口，依赖手工追加 SQL。
- 旧入口失败时仅落下 111 个对象，与当前库相比缺 88 个对象、1,253 个字段/视图列；不能将其当作完整新库。
- 当前入口改为单一结构基线、显式列名数据快照、版本化增量清单。历史脚本保留，但不再自动遍历执行。

## 源库本身的数据检查

| 检查 | 源库异常数 |
|---|---:|
| `symbols_without_config` | 0 |
| `group_symbols_without_group` | 0 |
| `group_symbols_without_custom_config` | 0 |
| `aliases_without_datasource` | 0 |
| `jobs_without_group` | 0 |
| `role_menu_missing_target` | 0（修复前 99） |

原库 99 条悬空关联已修复：98 条引用已删除菜单；另 1 条有效的“数据源”菜单明确关联到 `admin` 的超级管理员角色，`manager` 的高级经理角色已有该菜单而不重复添加。账户角色、其他有效授权均保留。关联总数由 571 变为 473，悬空数为 0。操作前已保存可回滚备份，范围和回读见 `admin-manager-permissions-20261201.json`。其他上述交易配置关系完整。

## 初始化配置记录数

| 表 | 初始化记录数 |
|---|---:|
| `bladex.ACT_APP_DATABASECHANGELOG` | 3 |
| `bladex.ACT_APP_DATABASECHANGELOGLOCK` | 1 |
| `bladex.ACT_CMMN_DATABASECHANGELOG` | 7 |
| `bladex.ACT_CMMN_DATABASECHANGELOGLOCK` | 1 |
| `bladex.ACT_CO_DATABASECHANGELOG` | 2 |
| `bladex.ACT_CO_DATABASECHANGELOGLOCK` | 1 |
| `bladex.ACT_DE_DATABASECHANGELOG` | 2 |
| `bladex.ACT_DE_DATABASECHANGELOGLOCK` | 1 |
| `bladex.ACT_DMN_DATABASECHANGELOG` | 6 |
| `bladex.ACT_DMN_DATABASECHANGELOGLOCK` | 1 |
| `bladex.ACT_FO_DATABASECHANGELOG` | 5 |
| `bladex.ACT_FO_DATABASECHANGELOGLOCK` | 1 |
| `bladex.ACT_GE_PROPERTY` | 12 |
| `bladex.ACT_ID_PROPERTY` | 1 |
| `bladex.activity_first_deposit_config` | 0 |
| `bladex.blade_client` | 12 |
| `bladex.blade_country` | 244 |
| `bladex.blade_datasource` | 4 |
| `bladex.blade_dept` | 6 |
| `bladex.blade_dict` | 77 |
| `bladex.blade_dict_biz` | 80 |
| `bladex.blade_email_config` | 0 |
| `bladex.blade_email_plat_address` | 0 |
| `bladex.blade_email_plat_from` | 0 |
| `bladex.blade_email_strategy` | 0 |
| `bladex.blade_email_template` | 4 |
| `bladex.blade_menu` | 416 |
| `bladex.blade_message_template` | 20 |
| `bladex.blade_message_template_language` | 48 |
| `bladex.blade_notice` | 3 |
| `bladex.blade_oss` | 2 |
| `bladex.blade_param` | 13 |
| `bladex.blade_post` | 7 |
| `bladex.blade_region` | 3228 |
| `bladex.blade_role` | 60 |
| `bladex.blade_role_menu` | 473 |
| `bladex.blade_role_scope` | 392 |
| `bladex.blade_scope_api` | 99 |
| `bladex.blade_scope_data` | 0 |
| `bladex.blade_tenant` | 1 |
| `bladex.blade_tenant_package` | 1 |
| `bladex.blade_top_menu` | 6 |
| `bladex.blade_top_menu_setting` | 85 |
| `bladex.blade_user` | 2 |
| `bladex.blade_user_dept` | 2 |
| `bladex.crm_client_group` | 1 |
| `bladex.market_data_source` | 3 |
| `bladex.market_datasource` | 4 |
| `bladex.market_datasource_sub_alias` | 12 |
| `bladex.market_symbol` | 42 |
| `bladex.payment_channel_config` | 4 |
| `bladex.payment_channel_language` | 0 |
| `bladex.payment_exchange_rate` | 0 |
| `bladex.payment_receive_resource` | 0 |
| `bladex.trade_account_group` | 5 |
| `bladex.trade_account_group_symbols` | 180 |
| `bladex.trade_holiday` | 13 |
| `bladex.trade_symbol_conf` | 180 |
| `bladex.trade_symbol_group` | 5 |
| `bladex.trade_symbols` | 36 |
| `bladex.vts_website` | 0 |
| `xxl-job-v2.4.1.xxl_job_group` | 6 |
| `xxl-job-v2.4.1.xxl_job_info` | 16 |
| `xxl-job-v2.4.1.xxl_job_lock` | 1 |
| `xxl-job-v2.4.1.xxl_job_user` | 1 |

私密字段通过运行时参数注入；示例文件不含实际值。源连接状态、调度游标、自动发现地址、引擎锁和两个管理账户的个人登录轨迹按策略重置，不作为配置差异。

最终重放验证明细见 `fresh-replay-20261201.json`；原库只读比对明细见 `live-audit-20261201.json`。


## 验证结果

- 14 项隔离 MySQL 8.0 回归通过，结果记录在权限修复报告中，包含真实 docker-entrypoint 首次启动、生产 TCP/TLS 客户端、权限修复范围与回滚保护。
- 新库与当前源库的字段、索引、外键、视图及基础配置数据差异均为 0。
- 当前源库的 37 个私密字段通过内存传输，在临时目标库中逐项验证一致；没有另存实际值。
- 重复执行保留后来修改的配置；错误版本校验值拒绝执行。
- 种子导入失败时事务回滚，修正输入后可以恢复；非空库拒绝灌入基线。
- 开发、测试、生产 Compose 均使用同一初始化入口；运行中的数据库只执行上述权限修复，未执行重建或版本登记。
