# VTS 交易系统架构

## 一、系统总览

VTS 是一套基于 Java 17、Spring Boot 和 BladeX 的外汇及 CFD 交易平台，覆盖客户管理、资金、行情、订单、持仓、风控、跟单和运营管理。

| 层次 | 当前模块 |
|------|----------|
| 接入层 | `blade-gateway`、`vts-client`、`vts-crm-manager`、`vts-agent-client`、`vts-tradingview` |
| 平台层 | `blade-auth`、`blade-system`、`blade-resource`、`blade-message`、`blade-email`、`blade-log` |
| 交易业务层 | `trade-core`、`trade-crm`、`trade-payment`、`trade-social`、`trade-agent`、`trade-activity`、`trade-operation` |
| 实时层 | `trade-market`、`trade-websocket`、`trade-listener` |
| 行情适配层 | MT5、PrimeXM、OneZero |
| 基础设施 | MySQL、Redis、RabbitMQ、Nacos、MinIO、XXL-Job |

## 二、核心服务职责

| 服务 | 职责 |
|------|------|
| `trade-core` | 账户、账户组、品种交易配置、订单、持仓、成交、保证金、盈亏和交易校验 |
| `trade-market` | 行情源配置、行情接收、品种映射、点差处理、K 线和行情缓存 |
| `trade-websocket` | 行情、账户、订单和持仓的实时订阅与推送 |
| `trade-crm` | 客户、KYC、银行卡和客户运营数据 |
| `trade-payment` | 入金、出金、支付通道和资金回调 |
| `trade-social` | 信号源、跟单关系、跟单订单和分润 |
| `trade-agent` | 代理商、层级和返佣管理 |
| `trade-operation` | 运营查询、报表和后台操作 |
| `trade-listener` | 交易事件消费和异步处理 |

## 三、请求与交易流程

```mermaid
flowchart LR
    CLIENT[客户端或管理端] --> GATEWAY[blade-gateway]
    GATEWAY --> CORE[trade-core]
    CORE --> VALIDATE[账户、账户组、品种、行情和保证金校验]
    VALIDATE --> ORDER[订单与持仓处理]
    ORDER --> MYSQL[(MySQL)]
    ORDER --> REDIS[(Redis)]
    ORDER --> MQ[RabbitMQ]
    MQ --> LISTENER[trade-listener]
    CORE --> WS[trade-websocket]
    LISTENER --> WS
    WS --> CLIENT
```

当前订单在 `trade-core` 内部完成成交、持仓和资金计算。外部 LP 对冲能力单独记录在 [VTS-LP-Abook.md](/Users/a1/vts/docs/VTS-LP-Abook.md)，不属于当前默认交易链路。

## 四、行情链路

行情适配器位于 `trade-quote-adapter`，当前包含以下三个模块。

| 适配器 | 模块 | 协议 | 用途 |
|--------|------|------|------|
| MT5 | `trade-quote-mt5` | MT5 API | 接收交易品种实时 tick |
| PrimeXM | `trade-quote-primexm` | FIX 4.4 | 接收 LP 行情 |
| OneZero | `trade-quote-onezero` | FIX 4.4 | 接收 LP 行情 |

```mermaid
flowchart LR
    MT5[MT5] --> ADAPTER[trade-quote-adapter]
    PXM[PrimeXM] --> ADAPTER
    OZ[OneZero] --> ADAPTER
    ADAPTER --> MARKET[trade-market]
    MARKET --> FILTER[品种映射、过滤和点差处理]
    FILTER --> PRICE[(Redis 行情快照)]
    PRICE --> WS[trade-websocket]
    PRICE --> CORE[trade-core 下单校验]
    MARKET --> KLINE[K 线查询与归档]
```

行情源通过 `QuoteSourceType` 统一管理。后台可以配置行情源、订阅品种、订阅别名、优先级和启用状态。行情快照和订阅映射保存在 Redis，客户端通过 `trade-websocket` 获取实时数据。

## 五、资金与异步事件

```mermaid
flowchart LR
    CLIENT[客户端或 CRM] --> PAYMENT[trade-payment]
    PAYMENT --> REVIEW[支付通道或人工审核]
    REVIEW --> CORE[trade-core AccountService]
    CORE --> RECORD[资金流水]
    CORE --> BALANCE[(余额与保证金)]
    CORE --> MQ[RabbitMQ]
    MQ --> MESSAGE[blade-message]
    MQ --> LISTENER[trade-listener]
```

资金变更、订单状态、持仓状态和通知通过 RabbitMQ 进行异步解耦。Redis 用于行情快照、交易基础数据、缓存清理和分布式锁。

## 六、跟单流程

```mermaid
flowchart LR
    LEAD[信号源账户] --> SOCIAL[trade-social]
    SOCIAL --> FOLLOW[跟单配置与跟随关系]
    LEAD --> EVENT[订单或持仓变化]
    EVENT --> COPY[生成跟随订单]
    COPY --> CORE[trade-core]
    CORE --> RESULT[跟随结果与盈亏]
    RESULT --> SOCIAL
    CORE --> WS[trade-websocket]
```

## 七、部署与服务发现

- Nacos 提供服务注册和配置管理。
- MySQL 保存业务数据和审计数据。
- Redis 提供缓存、行情快照和分布式锁。
- RabbitMQ 负责异步事件、消息和通知。
- Docker Compose 提供本地开发和测试环境。
- XXL-Job 执行行情重连、K 线处理和业务定时任务。

## 八、模块关系

```mermaid
flowchart TB
    CLIENTS[客户端、CRM 和代理商端] --> GATEWAY[blade-gateway]
    GATEWAY --> PLATFORM[Blade 平台服务]
    GATEWAY --> BUSINESS[交易业务服务]
    QUOTES[MT5、PrimeXM、OneZero] --> MARKET[trade-market]
    MARKET --> WS[trade-websocket]
    MARKET --> CORE[trade-core]
    BUSINESS --> CORE
    CORE --> DATA[(MySQL、Redis)]
    CORE --> MQ[RabbitMQ]
    MQ --> LISTENER[trade-listener]
    LISTENER --> WS
```
