# VTS 交易系统架构

## 一、系统总览

VTS（Virtual Trading System）交易系统是一套完整的外汇/CFD 交易后台，覆盖从客户开户、出入金、行情分发、订单撮合、风控到 LP 对冲的全链路。系统分为以下层次：

| 层次 | 包含服务 |
|------|----------|
| **接入层** | tradingview-api/ws、manager-api/ws、对外 Kafka |
| **核心业务层** | 账户服务、资金服务、实时计算中心、订单服务、交易服务 |
| **行情链路** | market-bridge、tickstore-service、market-join-service、market-bridge-service、Chronicle |
| **交易链路** | trade-bridge-service、Chronicle |
| **LP 连接** | FIX 协议对接 OneZero / PrimeXM 等流动性提供商 |
| **支撑服务** | 权限管理、配置服务、日志服务、产品服务、指标服务 |

---

## 二、接入层

| 服务 | 名称 | 协议 | 说明 |
|------|------|------|------|
| TV对接服务 | tradingview-api | HTTP/REST | TradingView 图表平台对接 |
| TV对接服务ws | tradingview-ws-api | WebSocket | TradingView 实时推送 |
| 标准对接服务 | manager-api | HTTP/REST | 标准交易客户端 API |
| 标准对接服务ws | manager-ws-api | WebSocket | 标准客户端实时推送 |
| 对外Kafka | — | Kafka | 外部系统事件接入 |

### 接入层路由

```
开户                         ──→ 账户服务 (account-service)
出入金                        ──→ 资金服务 (fund-service)
下单/修改/取消 挂单            ──→ 实时计算中心 → 挂单监控
新建/修改/取消 止盈止损         ──→ 实时计算中心 → 止盈止损监控
下单（市价/限价）+ 止盈止损     ──→ 交易服务 (mt-bypass-trade-service)
对外Kafka 订单数据             ──→ 交易服务 (mt-bypass-trade-service)
```

### TradingView 对接说明

TradingView 通过两套协议让用户在图表界面直接查看行情和操作交易，后端需分别实现：

#### 2.1 UDF（Universal Data Feed）— 历史行情数据

由 `tradingview-api (HTTP)` 实现，为 TradingView 图表提供 K 线历史数据。

| 端点 | 方法 | 功能 |
|------|------|------|
| `/config` | GET | 返回支持的分辨率、功能列表 |
| `/time` | GET | 返回服务器当前时间戳 |
| `/symbols?symbol=EURUSD` | GET | 品种元信息（合约大小、点值、最小手数等） |
| `/search?query=EUR` | GET | 品种模糊搜索 |
| `/history?symbol=&resolution=&from=&to=` | GET | OHLCV K 线历史数据 |
| `/quotes?symbols=EURUSD,XAUUSD` | GET | 当前最新报价快照 |

**数据来源**：
- K 线历史 → **tickstore-service**
- 实时报价快照 → **market-bridge**
- 品种元信息 → **product-service**

#### 2.2 Broker API — 账户 / 订单 / 持仓

由 `tradingview-api (HTTP)` 实现，让用户在 TradingView 图表上直接交易。

| 端点 | 方法 | 功能 |
|------|------|------|
| `/accounts` | GET | 账户列表及余额净值 |
| `/state` | GET | 账户实时状态（equity / margin / free margin） |
| `/orders` | GET | 当前挂单列表 |
| `/orders` | POST | 下单（市价 / 限价） |
| `/orders/{id}` | PATCH | 修改订单（止损止盈 / 挂单价格） |
| `/orders/{id}` | DELETE | 取消挂单 |
| `/positions` | GET | 当前持仓列表 |
| `/positions/{id}` | DELETE | 平仓 |
| `/executions` | GET | 成交历史 |

**数据来源**：
- 下单 / 平仓 → **mt-bypass-trade-service**
- 账户余额 / 净值 → **fund-service**
- 持仓 / 挂单 → **order-service**
- 账户信息 → **account-service**

#### 2.3 Streaming WebSocket — 实时推送

由 `tradingview-ws-api (WebSocket)` 实现，后端主动向 TradingView 前端推送以下数据：

| 推送内容 | 来源 | 说明 |
|----------|------|------|
| 实时 Tick（bid/ask） | market-bridge WebSocket | 价格更新，驱动 K 线实时绘制 |
| 订单状态变更 | computing-center 事件 | 成交 / 拒绝 / 止盈止损触发通知 |
| 账户 equity / margin 实时变化 | computing-center 事件 | 实时保证金水平，用于客户端风控提示 |

#### 2.4 TradingView 接入数据流

```
TradingView 前端图表
       │
       │ HTTP (UDF + Broker API)
       ▼
tradingview-api ──→ tickstore-service      (K 线历史)
               ──→ market-bridge           (实时报价快照)
               ──→ product-service         (品种元信息)
               ──→ mt-bypass-trade-service (下单 / 平仓)
               ──→ fund-service            (账户余额 / 净值)
               ──→ account-service         (账户信息)
               ──→ order-service           (持仓 / 挂单)
       │
       │ WebSocket (Streaming)
       ▼
tradingview-ws-api ──→ market-bridge WebSocket (实时 Tick)
                   ──→ computing-center 事件   (订单状态 / margin 变更)
```

> **注意**：`tradingview-api` 和 `tradingview-ws-api` 目前尚未在 `mt-manager-api` 中实现，需作为新服务开发。

---

## 三、账户服务 (account-service)

负责用户交易账户的全生命周期管理。

| 功能模块 | 说明 |
|----------|------|
| 账户信息 | 账户基本资料、登录凭证、账户状态管理 |
| 账户组信息 | 交易组配置（关联杠杆、点差、佣金规则） |

**数据流向**：
- **输入**：接入层 → 开户请求
- **输出**：账户组信息 → 实时计算中心（用于保证金计算）

---

## 四、资金服务 (fund-service)

管理用户资金的出入金、计算和流水记录。

| 步骤 | 说明 |
|------|------|
| 出入金 | 接收充值/提现请求 |
| 资金计算 | 计算可用余额、冻结金额、信用额度等 |
| 资金流水 | 生成完整的资金变动记录（审计用） |

**数据流**：
- **正向**：接入层 → 出入金 → 资金计算 → 资金流水
- **反向**：交易成交盈亏 → 资金计算 → 资金流水
- **输出**：账户余额 → 实时计算中心（用于保证金/爆仓监控）

---

## 五、实时计算中心 (computing-center)

系统核心引擎，实时消费行情数据，驱动挂单执行、止盈止损触发和爆仓强平。

### 5.1 挂单监控

实时比对行情与挂单价格，满足条件后触发执行。

| 挂单类型 | 监控价格 | 触发条件 |
|----------|----------|----------|
| 买挂单（Buy Limit / Buy Stop） | 行情**卖价**（Ask） | 卖价满足挂单执行条件 |
| 卖挂单（Sell Limit / Sell Stop） | 行情**买价**（Bid） | 买价满足挂单执行条件 |

### 5.2 止盈止损监控

持仓订单的止盈止损持续监控。

| 类型 | 监控价格 | 触发条件 | 方向 |
|------|----------|----------|------|
| 买止盈（Buy TP） | 行情卖价（Ask） | 卖价 **>** 目标价格 | 平仓获利 |
| 买止损（Buy SL） | 行情卖价（Ask） | 卖价 **<** 目标价格 | 平仓止损 |
| 卖止盈（Sell TP） | 行情买价（Bid） | 买价 **<** 目标价格 | 平仓获利 |
| 卖止损（Sell SL） | 行情买价（Bid） | 买价 **>** 目标价格 | 平仓止损 |

### 5.3 爆仓监控（Margin Call / Stop Out）

持续监控账户保证金水平，当低于警戒线时执行强制平仓。

| 步骤 | 说明 |
|------|------|
| 检测 | 账户保证金水平 < 警戒线，且户相继平保证金会比例超限 |
| 执行 | 持仓总亏损由大到小逐步平仓 |
| 终止 | 直至保证金水平恢复正常 |

### 5.4 数据流

```
输入：
  ← 行情数据（来自行情链路，实时 tick）
  ← 账户组信息（来自账户服务）
  ← 订单数据（来自交易服务，反馈已成交订单用于持仓跟踪）

输出：
  → 账户组信息 → 订单服务（触发订单处理）
```

---

## 六、订单服务 (order-service)

订单生成和预处理引擎，接收实时计算中心触发的交易信号，完成订单所需的各项计算后输出。

| 功能模块 | 说明 |
|----------|------|
| 计算合约 | 根据品种和手数计算合约价值 |
| 查询镜仓 → 计算保证金 | 查询对手仓位（镜仓），计算所需保证金 |
| 计算费率 | 计算点差、佣金、隔夜利息等费率 |
| 订单处理 | 生成最终订单结构 |

**数据流**：
- **输入**：账户组信息（来自实时计算中心）
- **输出**：订单数据 + 资金数据 → 交易服务 / 桥服务

---

## 七、交易服务 (mt-bypass-trade-service)

交易执行核心，负责合规校验、持仓计算和市价单执行。

| 功能模块 | 说明 |
|----------|------|
| 交易合规检查 | 校验交易时间、品种可交易状态、最大持仓量等合规规则 |
| 计算持仓 | 实时计算账户持仓头寸和浮动盈亏 |
| 计算手续费（市） | 计算市价单的手续费和佣金 |

**数据流**：
- **输入**：
  - 接入层 → 市价/限价下单请求
  - 订单服务 → 订单数据 + 资金数据
  - 对外 Kafka → 外部订单数据
  - 桥服务 → LP 成交回报（Kafka: 下市价单/订单数据）
- **输出**：
  - 下市价单 → 桥服务 (trade-bridge-service)，发往 LP 执行
  - 订单数据 → 实时计算中心（反馈，用于更新持仓和保证金监控）

---

## 八、行情链路（Market Data Pipeline）

行情数据从 LP 到客户端的完整传输链路。

### 8.1 服务清单

| 服务 | 名称 | 功能 | 说明 |
|------|------|------|------|
| 行情连接服务 | Chronicle | FIX 协议连接 LP | 通过 FIX 4.4 从 OZ/PE 接收原始行情 |
| 桥服务 | market-bridge-service | 行情桥接 | 协议转换，将 FIX 行情转为内部格式 |
| 行情处理服务 | market-join-service | 产品加点 + 滤价 | 按产品配置加减点差、过滤异常报价 |
| 行情服务 | market-bridge | 行情推送 | 通过 WebSocket 向客户端/计算中心推送行情 |
| K线服务 | tickstore-service | K线合成 | 基于 tick 数据合成各周期 K 线（1m/5m/1h/1d 等） |

### 8.2 数据流

```
LP (行情 OZ/PE)
   │
   │ FIX: 行情
   ▼
行情连接服务 (Chronicle)
   │
   ▼
桥服务 (market-bridge-service)
   │
   ▼
行情处理服务 (market-join-service)
   ├── 产品加点（按组配置加减 spread）
   └── 滤价（过滤异常 tick）
   │
   │ WebSocket
   ▼
行情服务 (market-bridge) ──→ 行情推送到客户端 / 实时计算中心
   │
   ▼
K线服务 (tickstore-service) ──→ K线合成 & 存储
```

---

## 九、交易链路（Trade Execution Pipeline）

交易指令从内部系统到 LP 的执行和回报链路。

### 9.1 服务清单

| 服务 | 名称 | 功能 | 说明 |
|------|------|------|------|
| 桥服务 | trade-bridge-service | 交易桥接 | 将内部订单转换为 FIX 交易指令 |
| 交易连接服务 | Chronicle | FIX 协议连接 LP | 通过 FIX 向 OZ/PE 发送交易指令并接收回报 |

### 9.2 数据流

```
正向（下单执行）：
  交易服务 (mt-bypass-trade-service)
     │ 下市价单
     ▼
  桥服务 (trade-bridge-service)
     │
     ▼
  交易连接服务 (Chronicle)
     │ FIX: 下市价单 / 订单数据
     ▼
  LP (交易 OZ/PE)

反向（成交回报）：
  LP (交易 OZ/PE)
     │ FIX: 成交回报
     ▼
  交易连接服务 (Chronicle)
     │
     ▼
  桥服务 (trade-bridge-service)
     │ Kafka: 下市价单 / 订单数据
     ▼
  交易服务 (mt-bypass-trade-service)
```

---

## 十、LP 连接层

系统通过 FIX 4.4 协议对接外部流动性提供商（LP），分为两条独立通道：

| 通道 | 方向 | 协议 | 对端 |
|------|------|------|------|
| 行情通道 | LP → 系统 | FIX 4.4: 行情 | OZ (OneZero) / PE (PrimeXM) |
| 交易通道 | 系统 ↔ LP | FIX 4.4: 下市价单 / 成交回报 | OZ (OneZero) / PE (PrimeXM) |

### 10.1 OneZero（OZ）FIX 4.4 Taker API

OneZero 通过统一的 FIX 4.4 会话同时提供**行情**和**交易**两条通道（ESP 1.16.3）：

**行情能力**

| FIX 消息 | Tag | 方向 | 说明 |
|----------|-----|------|------|
| MarketDataRequest | V | 发送 | 订阅/取消订阅品种行情 |
| MarketDataSnapshotFullRefresh | W | 接收 | 全量行情快照 |
| MarketDataIncrementalRefresh | X | 接收 | 增量行情更新 |
| QuoteCancel | Z | 发送 | 取消现有报价订阅 |
| SecurityListRequest | x | 发送 | 查询品种列表 |
| SecurityList | y | 接收 | 品种元信息（合约大小、点值等） |

**交易能力**

| FIX 消息 | Tag | 方向 | 说明 |
|----------|-----|------|------|
| NewOrderSingle | D | 发送 | 市价单（Type D: Previously Quoted 基于 ESP 报价） |
| ExecutionReport | 8 | 接收 | 成交确认 / 拒绝回报（`ExecType=F` 成交，`=8` 拒绝） |
| OrderCancelRequest | F | 发送 | 撤销未成交挂单 |
| OrderCancelReject | 9 | 接收 | 撤单被拒绝 |

**支持的订单类型**

| OrdType (Tag 40) | TimeInForce (Tag 59) | 说明 |
|------------------|----------------------|------|
| `1` Market | `3` IOC / `4` FOK | 市价单 |
| `2` Limit | `0` Day / `1` GTC / `3` IOC / `4` FOK | 限价单 |
| `D` Previously Quoted | `3` IOC / `4` FOK | 基于 ESP 报价的 Taker 订单（推荐） |

参考文档：`docs/onezero-fix-4.4-taker-api-zh.md`

### 10.2 PrimeXM（PE）FIX 4.4

PrimeXM 在当前 VTS 实现中**仅用作行情源**，交易通道未实现：

| FIX 消息 | 方向 | 说明 |
|----------|------|------|
| MarketDataRequest (V) | 发送 | 订阅品种 |
| MassQuote (i) | 接收 | 增量行情（PXM 扩展） |
| MarketDataSnapshotFullRefresh (W) | 接收 | 全量行情快照 |
| NewOrderSingle (D) | ❌ 未实现 | 交易通道待开发 |
| ExecutionReport (8) | ❌ 未实现 | 成交回报待开发 |

实现类：`trade-quote-source-plugins/quote-source-primexm/…/PrimexmMarketServiceImpl.java`

### 10.3 VTS 当前 B-Book 架构说明

> **重要**：VTS 当前是纯 B-Book 系统，订单在内部成交，不路由到任何 LP。

```
客户下单 → trade-core（内部撮合）→ BagOrder 持仓
❌ 无 A-Book 路由，无 NewOrderSingle 发往 LP
```

如需增加 A-Book 对冲（飞单）能力，参见：`docs/VTS-LP-Hedging.md`

### 10.4 行情链路连接架构

```
LP（PrimexM / OneZero）
   │ FIX 4.4（行情通道）
   ▼
trade-market（QuoteSourceServiceImpl 工厂）
   ├── PrimexmMarketServiceImpl   — MassQuote + MarketDataSnapshot
   ├── Mt5MarketServiceImpl       — MT5 API tick
   ├── BinanceMarketServiceImpl   — WebSocket
   └── HuobiMarketServiceImpl     — WebSocket
   │
   ▼
MarketServiceImpl（加点差 + 过滤）
   │
   ▼
Redis（MARKET_SPREAD_PRICE / MARKET_SPREAD_DEPTH）
   │
   ▼
trade-core（下单时读取报价）

### 10.5 交易链路连接架构（规划/A-Book）

LP（OneZero / PrimexM）
   ↑↓ FIX 4.4（交易通道）
quote-source-onezero / quote-source-primexm（新增交易方法）
   ↑↓
IDsMarketService#placeOrder / onExecutionReport
   ↑↓
trade-core（A/B-Book 路由判断，基于账户组配置）
```

---

## 十一、支撑服务

### 11.1 权限管理 (user-service)

| 功能模块 | 说明 |
|----------|------|
| 用户管理 | 系统用户 CRUD、密码策略 |
| 角色管理 | 角色定义和权限分配 |
| 部门管理 | 组织架构维护 |
| 岗位管理 | 岗位职责定义 |

### 11.2 配置服务 (config-service)

| 功能模块 | 说明 |
|----------|------|
| 桥配置 | LP 桥接参数配置（FIX session、路由规则等） |
| 币种 | 交易币种和汇率配置 |
| 代付 | 代付通道配置 |

### 11.3 日志服务 (mt-bypass-log-service)

| 功能模块 | 说明 |
|----------|------|
| 业务日志 | 交易操作、风控事件、系统异常等全链路日志 |

### 11.4 产品服务 (product-service)

| 功能模块 | 说明 |
|----------|------|
| 产品信息 | 交易品种基本信息（合约大小、点值、交易时间等） |
| 产品组信息 | 品种分组配置（外汇、贵金属、指数、加密货币等） |
| 节假日 | 各市场节假日休市配置 |

### 11.5 指标服务 (admin-report-service)

| 功能模块 | 说明 |
|----------|------|
| 后台监控 | 系统运行状态、服务健康度 |
| 资金流水 | 出入金流水查询和统计 |
| 每日报告 | 日终报表（客户盈亏、交易量、净头寸等） |
| 数据统计 | 多维度业务数据分析 |

---

## 十二、核心数据流全景

```
┌─────────────────────────────────────────────────────────────────────────────────┐
│                              MT Bypass 交易系统                                       │
│                                                                                 │
│  ┌──────────┐    开户    ┌──────────────┐   出入金   ┌──────────────┐              │
│  │          │──────────→│  账户服务      │──────────→│  资金服务     │              │
│  │          │           │ account-svc   │          │  fund-svc    │              │
│  │          │──────────────────────────────────────→│ ·出入金       │              │
│  │  接入层   │           │ ·账户信息      │          │ ·资金计算 ────────→ 实时计算中心│
│  │          │           │ ·账户组信息    │          │  (账户余额)   │  (保证金监控)  │
│  │          │           │               │          │ ·资金流水     │              │
│  │ TV-api   │           └──────┬───────┘          └──────┬───────┘              │
│  │ TV-ws    │                  │账户组信息                                       │
│  │ mgr-api  │  下单/挂单  ┌─────▼────────────────────────┐                       │
│  │ mgr-ws   │──────────→│  实时计算中心 computing-center │←── 行情数据            │
│  │          │  止盈止损  │  ┌────────────────────────┐   │    ┌────────────────┐ │
│  │ 对外Kafka │──────────→│  │ 挂单监控               │   │    │  订单服务       │ │
│  │          │           │  │ ·买挂单→卖价满足→执行   │   │───→│ order-svc     │ │
│  │          │           │  │ ·卖挂单→买价满足→执行   │   │账户 │ ·计算合约     │ │
│  └────┬─────┘           │  └────────────────────────┘   │组信 │ ·查询镜仓     │ │
│       │                 │  ┌────────────────────────┐   │息   │ ·计算保证金   │ │
│       │                 │  │ 止盈止损监控            │   │    │ ·计算费率     │ │
│       │                 │  │ ·买止盈: 卖价>目标价    │   │    │ ·订单处理     │ │
│       │                 │  │ ·买止损: 卖价<目标价    │   │    └───────┬────────┘ │
│       │                 │  │ ·卖止盈: 买价<目标价    │   │            │订单数据   │
│       │                 │  │ ·卖止损: 买价>目标价    │   │            │资金数据   │
│       │                 │  └────────────────────────┘   │            ▼           │
│       │                 │  ┌────────────────────────┐   │    ┌────────────────┐ │
│       │  市价/限价单     │  │ 爆仓监控               │   │    │  交易服务       │ │
│       │─────────────────│→ │ ·保证金<警戒线          │   │←───│ mt-bypass-trade-svc │ │
│       │  订单数据        │  │ ·逐步平仓(亏损大→小)   │   │订单 │ ·交易合规检查 │ │
│       │─────────────────│→ │ ·直至保证金正常         │   │数据 │ ·计算持仓     │ │
│       │                 │  └────────────────────────┘   │    │ ·计算手续费   │ │
│       │                 └───────────────────────────────┘    └───────┬────────┘ │
│       │                                                              │下市价单   │
│       │                                        盈亏结算              │           │
│       │  ←──────────────────────────────────── 资金服务 ←───────────┘           │
│       │                                                              ▼           │
│  ─────┼──────────────── 行情链路 ────────────────────────────────────────────── │
│       │                                                                         │
│  行情服务          行情处理服务          桥服务              行情连接服务    LP    │
│  market-bridge ←ws← market-join-svc ←── market-bridge-svc ←── Chronicle ←FIX── │
│  ·行情推送          ·产品加点                                  行情: OZ/PE       │
│       ├──→ 实时计算中心（行情数据）                                               │
│       │             ·滤价                                                        │
│       ▼                                                                         │
│  K线服务                                                                        │
│  tickstore-svc                                                                  │
│  ·K线合成                                                                        │
│                                                                                  │
│                     桥服务              交易连接服务                    LP        │
│                 trade-bridge-svc ──── Chronicle ──FIX──→  交易: OZ/PE   │
│                      ▲    │                                              │
│                      │    │ Kafka: 订单数据                              │
│                      │    └────→ 交易服务                                │
│                      │                                                   │
│  ─────────────── 交易链路 ──────────────────────────────────────────────  │
│                                                                          │
│  ─────────────── 支撑服务 ──────────────────────────────────────────────  │
│                                                                          │
│  权限管理         配置服务          日志服务            产品服务          │
│  user-svc        config-svc       mt-bypass-log-svc   product-svc       │
│  ·用户管理        ·桥配置           ·业务日志      ·产品信息              │
│  ·角色管理        ·币种                           ·产品组信息             │
│  ·部门管理        ·代付                           ·节假日                 │
│  ·岗位管理                                                               │
│                                                                          │
│  指标服务 admin-report-svc                                               │
│  ·后台监控  ·资金流水  ·每日报告  ·数据统计                               │
└──────────────────────────────────────────────────────────────────────────┘
```

---

## 十三、系统架构 Mermaid 图

```mermaid
flowchart TB
    %% ==================== 接入层 ====================
    subgraph AccessLayer["🔌 接入层"]
        direction TB
        TV["TV对接服务<br/>(tradingview-api)"]
        TV_WS["TV对接服务ws<br/>(tradingview-ws-api)"]
        MGR["标准对接服务<br/>(manager-api)"]
        MGR_WS["标准对接服务ws<br/>(manager-ws-api)"]
        EXT_KAFKA[("对外 Kafka")]
    end

    %% ==================== 账户 & 资金 ====================
    subgraph AccountService["👤 账户服务 (account-service)"]
        ACC_INFO["账户信息"]
        ACC_GROUP["账户组信息"]
    end

    subgraph FundService["💰 资金服务 (fund-service)"]
        DEPOSIT["出入金"] --> FUND_CALC["资金计算"] --> FUND_FLOW["资金流水"]
    end

    %% ==================== 实时计算中心 ====================
    subgraph CC["⚡ 实时计算中心 (computing-center)"]
        direction TB
        subgraph PM["挂单监控"]
            BUY_P["买挂单"] -->|"行情卖价满足条件"| EXEC_BUY["执行"]
            SELL_P["卖挂单"] -->|"行情买价满足条件"| EXEC_SELL["执行"]
        end
        subgraph SLTP["止盈止损监控"]
            BTP["买止盈"] -->|"卖价 > 目标价"| T1["触发平仓"]
            BSL["买止损"] -->|"卖价 < 目标价"| T2["触发平仓"]
            STP["卖止盈"] -->|"买价 < 目标价"| T3["触发平仓"]
            SSL["卖止损"] -->|"买价 > 目标价"| T4["触发平仓"]
        end
        subgraph MC["爆仓监控"]
            MARGIN["保证金 < 警戒线"] -->|"亏损由大到小逐步平仓"| NORMAL["直至保证金正常"]
        end
    end

    %% ==================== 订单服务 ====================
    subgraph OrderService["📋 订单服务 (order-service)"]
        CALC_CONTRACT["计算合约"]
        QUERY_MIRROR["查询镜仓"] --> CALC_MARGIN["计算保证金"]
        CALC_FEE["计算费率"]
        ORDER_PROC["订单处理"]
    end

    %% ==================== 交易服务 ====================
    subgraph TradeService["📈 交易服务 (mt-bypass-trade-service)"]
        COMPLIANCE["交易合规检查"]
        CALC_POS["计算持仓"]
        CALC_COMM["计算手续费(市)"]
    end

    %% ==================== 行情链路 ====================
    subgraph MarketPipeline["📊 行情链路"]
        direction LR
        CHRONICLE_M["行情连接服务<br/>(Chronicle)"]
        MBS["桥服务<br/>(market-bridge-service)"]
        MJS["行情处理服务<br/>(market-join-service)<br/>产品加点 | 滤价"]
        MB["行情服务<br/>(market-bridge)<br/>行情推送"]
        TS["K线服务<br/>(tickstore-service)<br/>K线合成"]
    end

    %% ==================== 交易链路 ====================
    subgraph TradePipeline["🔀 交易链路"]
        direction LR
        TBS["桥服务<br/>(trade-bridge-service)"]
        CHRONICLE_T["交易连接服务<br/>(Chronicle)"]
    end

    %% ==================== LP ====================
    LP_QUOTE["🏦 LP 行情<br/>OZ / PE"]
    LP_TRADE["🏦 LP 交易<br/>OZ / PE"]

    %% ==================== 支撑服务 ====================
    subgraph Support["🔧 支撑服务"]
        direction LR
        USER_SVC["权限管理<br/>(user-service)<br/>用户|角色|部门|岗位"]
        CONFIG_SVC["配置服务<br/>(config-service)<br/>桥配置|币种|代付"]
        LOG_SVC["日志服务<br/>(mt-bypass-log-service)<br/>业务日志"]
        PRODUCT_SVC["产品服务<br/>(product-service)<br/>产品信息|产品组|节假日"]
        REPORT_SVC["指标服务<br/>(admin-report-service)<br/>后台监控|资金流水|报告|统计"]
    end

    %% ==================== 连线 ====================

    %% 接入层 → 核心服务
    AccessLayer -->|开户| AccountService
    AccessLayer -->|出入金| DEPOSIT
    AccessLayer -->|"下单/修改/取消 挂单"| PM
    AccessLayer -->|"新建/修改/取消 止盈止损"| SLTP
    AccessLayer -->|"下单(市/限)+止盈止损"| TradeService
    EXT_KAFKA -->|订单数据| TradeService

    %% 账户 → 实时计算中心
    ACC_GROUP -.->|账户组信息| CC

    %% 行情 → 实时计算中心
    MB -.->|行情数据| CC

    %% 实时计算中心 → 订单服务
    CC -->|"账户组信息"| OrderService

    %% 订单服务 → 交易服务
    OrderService -->|"订单数据 + 资金数据"| TradeService

    %% 交易服务 → 资金服务（盈亏结算）
    TradeService -->|"盈亏结算"| FUND_CALC

    %% 资金服务 → 实时计算中心（账户余额用于保证金监控）
    FUND_CALC -.->|"账户余额"| CC

    %% 交易服务 ↔ 实时计算中心（反馈）
    TradeService -->|"订单数据(反馈)"| CC

    %% 交易服务 → 交易链路
    TradeService -->|下市价单| TBS
    TBS --> CHRONICLE_T

    %% 交易链路 ↔ LP
    CHRONICLE_T <-->|"FIX: 下市价单/订单数据"| LP_TRADE

    %% LP 成交回报 → 交易服务
    TBS -->|"Kafka: 下市价单/订单数据"| TradeService

    %% 行情链路
    LP_QUOTE <-->|"FIX: 行情"| CHRONICLE_M
    CHRONICLE_M --> MBS
    MBS --> MJS
    MJS -->|ws| MB
    MB --> TS
```

---

## 十四、关键设计要点

1. **行情与交易分离**：行情链路和交易链路使用独立的 Chronicle 实例和 FIX Session，互不干扰
2. **实时计算中心是核心**：所有条件单（挂单、止盈止损、爆仓）的触发都由计算中心驱动，而非客户端轮询
3. **双向数据流**：交易服务成交后将订单数据反馈给实时计算中心，用于更新持仓和保证金监控
4. **LP 多通道**：通过 OZ (OneZero) / PE (PrimeXM) 等多 LP 实现流动性聚合和故障切换
5. **Kafka 解耦**：LP 回报通过 Kafka 异步传递给交易服务，避免 FIX 回调阻塞
6. **行情处理管线化**：原始行情经过桥接 → 加点/滤价 → WebSocket 推送，逐级处理
