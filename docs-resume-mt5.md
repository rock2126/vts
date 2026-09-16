# 简历项目经验 — MT5 外汇交易平台

> 基于 `mt5-manager-api` 与 `bifufx-api` 两个项目的实际代码分析整理。
> 提供两个版本：**详细版**（面试深挖用）和 **精简版**（简历一页纸用）。

---

## 一、项目总览

**项目名称**：BifuFX 综合外汇金融交易平台（MT5 交易系统）

**项目描述**：面向 C 端用户的综合外汇交易平台，覆盖 MT5 真实交易、行情 K 线、跟单、佣金分润、出入金、理财等完整业务。后端基于 Go 微服务（Kratos v2）+ Python（MT5 Manager 封装），K8s 云原生部署，gRPC 服务间通信，Kafka 事件驱动。

**技术栈**：
- 后端：Go 1.24 / Kratos v2 / gRPC / Protobuf / Wire / sqlc
- MT5 封装层：Python 3.13 / FastAPI / WebSocket / MT5Manager Windows DLL（Wine 容器化）
- 存储：MySQL 5.7 / Redis 7 / Kafka
- 可观测：Prometheus / OpenTelemetry / Jaeger / 飞书告警
- 部署：Kubernetes / Envoy Gateway（Gateway API）/ Helm / Wine 容器

**我的角色**：核心开发（MT5 交易链路、MT5 Manager 封装服务、行情数据管道）

---

## 二、详细版项目经验

### 项目一：MT5 Manager API 微服务集群（Python / gRPC / Wine 容器化）

**背景与难点**：
MetaTrader 5 的 Manager API 是 **Windows-only 的 C++ DLL**，官方不提供 Linux 支持，而公司基础设施全部基于 Linux K8s。平台需要将 MT5 的用户管理、资金操作、交易执行、行情推送等能力以标准微服务形式暴露给上层 30+ 个 Go 业务服务。

**核心工作**：

1. **Wine 容器化方案落地**：设计 `tobix/pywine:3.13` 容器方案，在 Linux K8s 上通过 Wine 模拟层运行 Python + MT5Manager DLL，解决了 Windows-only 依赖上云的问题，避免了采购 Windows 节点的高成本。

2. **双协议微服务拆分**：将单体封装拆分为 **12 个微服务**（trade / query / admin / async / notification / quotes / monitoring / config / reports 等），通过环境变量 `MT5_SERVICE_MODE` + 方法白名单灵活裁剪部署单元；对外统一经 **Envoy Gateway（K8s Gateway API）** 路由——GRPCRoute 按 gRPC method 精确匹配、HTTPRoute 按 `/api/v1/*` 路径前缀路由，客户端无感知后端拆分。

3. **gRPC + HTTP/WebSocket 三协议接入**：gRPC（9001）+ FastAPI REST（8080，自动生成 OpenAPI 3 / Swagger）+ WebSocket 实时推送（订单 / 成交 / 持仓 / 行情 tick / Margin Call 爆仓预警 / 配置变更 7 类事件流）。

4. **MT5 连接池**：实现 MT5 Manager 连接池（min 5 / max 20 可配），支撑高并发交易请求复用昂贵的 DLL 连接。

5. **生产级配套**：多种认证模式（JWT / ApiKey+HMAC / 内部令牌，gRPC 与 HTTP 共用）、Prometheus 监控、OpenTelemetry 链路追踪、飞书告警。

**成果**：
- 12 个微服务 + 3 协议统一接入，支撑上层 30+ Go 服务的全部 MT5 能力调用
- Wine 容器化方案使 Windows-only 组件无缝融入 Linux K8s 体系，节省独立 Windows 集群成本

---

### 项目二：bifufx-api 外汇交易核心链路（Go / Kratos 微服务）

**背景**：
平台核心交易服务，负责 C 端用户的外汇下单、改单、平仓、批量操作、持仓与历史查询，直连 MT5 Manager gRPC，涉及真实资金操作，对正确性、可用性、资金安全要求极高。

**核心工作**：

1. **自研 MT5 gRPC SDK（`utils/mt5`，22 个文件）**：
   - 自研 gRPC 连接池：轮询负载均衡、指数退避自动重连（100ms→2s）、30s 健康检查、keepalive 调优（解决 NLB 350s 空闲静默断连问题）
   - **出入金独立连接池**：与交易流量物理隔离，保障资金操作稳定性
   - **流式行情管理器**：订阅服务端流 `StreamEvents`，自动重连 + 心跳 + 最新报价缓存
   - **按 login 号段的双服务器透明路由**：注册多号段（测试/DEMO/公域/私域），18 个 `Routed` 封装函数按账户号段自动路由新老 MT5 服务器，支撑账户零停机迁移

2. **完整交易链路实现**（下单/改单/平仓/撤单/批量，单次批量上限 100 单）：
   - 多层风控前置：账户迁移锁 → 开仓总开关（配置驱动）→ 交易时段校验（含 DST 夏令时）→ 实时余额校验 → MT5 服务端 StopsLevel 兜底
   - i18n 多语言错误文案、MT5 RetCode 语义映射（如 RetCode 13 → "订单不存在"）
   - 修复 expiration 6 种时间格式归一化问题，规避 Python `fromisoformat` 毫秒解析失败导致的 MT5 Error 10022
   - 交易成功后异步回写本地 DB 余额 + Kafka 异步 GA4 埋点上报

3. **MT5 账户迁移编排器（资金安全设计）**：
   - 设计 **13 步状态机**（snapshot → create_user → deposit → withdraw → verified → completed），持仓账户含到期强平分支
   - 全部进度落库，进程重启后**幂等续跑**；余额对账不平 / login 冲突不自动重试，转人工
   - 配套 live 演练测试（内存 Redis 桩 + 真实 DB/MT5 链路）

4. **读路径多级降级**：持仓/挂单查询实现 TradFi → mtdata 镜像库（只读）→ Manager gRPC 实时查询的三级降级，灰度接入新数据面不引入新的不可用风险。

5. **行情数据工程（trading 服务）**：
   - 1 分钟 K 线实时同步 + goroutine 池聚合为 5/15/30/60/240/1440 分钟共 7 档时间框架
   - OHLC 连续性修复（去重、open 对齐前收、high/low 约束修正）
   - 品种改名双名合并（历史数据免迁移）、DST 动态时区偏移
   - **价格提醒引擎**：内存 bid/ask 双向索引，每个 tick O(1) 匹配用户提醒规则，配置变更经 Kafka 消费者同步

6. **测试体系**：MT5 gRPC 测试 **51 个用例覆盖全部 28 个方法（100%）**，含只读/写操作分级执行、号段路由单测、合约测试。

**成果**：
- 支撑平台完整外汇交易业务，交易链路多层风控 + 资金操作零事故
- 双服务器透明路由方案支撑全量账户老→新 MT5 服务器零停机迁移
- 28 个 MT5 方法 100% 测试覆盖，保障对接层稳定性

---

## 三、精简版（简历直接使用）

### BifuFX 外汇交易平台（Go / Python / K8s）

**技术栈**：Go、Kratos、gRPC、Python、FastAPI、WebSocket、MySQL、Redis、Kafka、Kubernetes、Envoy Gateway、Prometheus、OpenTelemetry

**项目描述**：综合外汇金融交易平台，包含 MT5 交易、行情 K 线、跟单、出入金等完整业务，30+ Go 微服务 + 12 个 MT5 封装微服务，K8s 云原生部署。

**职责与成果**：

- **MT5 Manager 封装服务**：将 Windows-only 的 MT5Manager DLL 通过 **Wine 容器化**方案迁入 Linux K8s，拆分为 12 个微服务，提供 gRPC + REST + WebSocket 三协议接入，经 Envoy Gateway 统一路由，支撑上层 30+ 服务调用
- **自研 MT5 gRPC SDK**：实现连接池（自动重连/健康检查/keepalive 调优）、出入金独立连接池、流式行情管理器、**按账户号段的新老双服务器透明路由**，支撑全量账户零停机迁移
- **外汇交易核心链路**：实现下单/改单/平仓/批量操作（单次 100 单）完整链路，设计迁移锁、开仓开关、交易时段（DST）、余额校验等多层风控，交易后异步回写 + Kafka 埋点
- **MT5 账户迁移编排器**：设计 13 步状态机 + 幂等续跑 + 持仓强平分支 + 余额对账，保障真实资金操作安全
- **行情数据工程**：1 分钟 K 线实时同步聚合 7 档时间框架、OHLC 连续性修复、tick 级价格提醒引擎（内存索引 O(1) 匹配）
- **质量保障**：MT5 对接层 28 个方法 100% 测试覆盖（51 个用例），读路径三级降级（镜像库 → 实时查询）

---

## 四、面试深挖要点（Q&A 准备）

| 可能的问题 | 回答要点 |
|---|---|
| 为什么用 Wine？ | MT5Manager DLL 是 Windows-only，Wine 容器是唯一能在 Linux K8s 运行的低成本方案；对比过 Windows 节点（成本高）和原生 Linux（不支持） |
| 双服务器路由怎么做的？ | 按 MT5 login 号段（8 位方案：测试 10 / DEMO 13-15 / 公域 25 / 私域 26）注册号段表，18 个 Routed 函数封装统一入口，业务层无感知 |
| 迁移状态机如何保证资金安全？ | 每步落库、幂等续跑、余额对账不平/login 冲突不自动重试转人工、持仓账户先强平再迁移、live 演练测试验证 |
| 连接池踩过什么坑？ | NLB 350s 空闲静默断连 → keepalive 2min 主动 ping；gRPC `ENHANCE_YOUR_CALM` → MinTime 调到 5min；100MB 消息上限 |
| 批量平仓怎么实现的？ | 单次上限 100，一次 gRPC 调用，Python 端批量查持仓 + 串行 DealerSend，逐单结果映射返回 |
| K 线聚合怎么做的？ | 1 分钟定时器拉取 → 10 并发 goroutine 池 + 10 万容量 taskCh → 聚合 7 档框架 → OHLC 修复（open 对齐前收） |
| 价格提醒为什么快？ | 内存 bid/ask 双向 map 索引，每个 tick O(1) 匹配，配置变更走 Kafka 消费者保证多实例一致 |

---

## 五、量化数据速查

| 指标 | 数值 |
|---|---|
| bifufx-api 业务服务目录 | 33 个 |
| MT5 Manager 微服务 | 12 个 |
| payment 服务 RPC 数 | 375+ |
| MT5 Manager 协议 | 10 个 proto / 9 个子服务 / 28+ 方法 |
| MT5 SDK 文件数 | 22 个（utils/mt5） |
| Kafka writer（payment 单服务） | 29 个 |
| MT5 测试用例 | 51 个，28 方法 100% 覆盖 |
| K 线时间框架 | 7 档（1m~1d） |
| 批量交易上限 | 100 单/次 |
| 迁移状态机 | 13 步 |
