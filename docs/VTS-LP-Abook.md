# VTS LP 对冲（飞单）架构说明

> 最后更新：2026-04-15

---

## 一、总体架构

### 功能概览

- A-Book 飞单（开仓 + 平仓）
- OZ / PXM 行情接入
- 部分成交回报
- 撤单（OrderCancelRequest）
- 对冲报表（trade-operation）
- 品种维度 A/B 配置

### A-Book 飞单完整链路

VTS 在内部成交事务中登记 A-Book 对冲量，后台向 OneZero 或 PrimexM 提交委托，执行回报更新 LP 成交量及订单摘要。

```
客户下单
   │
   ▼
trade-core（内部引擎）
   ├── 从 Redis 读取报价（bid/ask + 点差）
   ├── 校验保证金、交易时间、品种状态
   ├── 生成 OrdersEntity（成交记录）
   └── 生成 BagOrderEntity（持仓头寸）
   │
   ├── [B_BOOK] 直接返回（默认）
   │
   └── [A_BOOK] → 成交登记 → HedgeDispatchService → IHedgeClient.submitHedge(HedgeOrderVO)
              │  POST /tradeMarket/hedge/submit
              ▼
        trade-market（LpApiController）
              │
              ├── OZ: OnezeroMarketServiceImpl.placeOrder()
              │       → StreamInitiator.sendOrder()
              │       → FIX NewOrderSingle (D) → OneZero
              │
              └── PXM: PrimexmMarketServiceImpl.placeOrder()
                      → StreamInitiator.sendOrder()
                      → FIX NewOrderSingle (D) → PrimexM

ExecutionReport (8) 回报 → ILpResultListener → LpResultListenerImpl
   → POST /coreFeign/orders/lpCallback → trade-core
   → 更新 OrdersEntity: lpOrderId, lpName, hedgeStatus, lpExecPrice
```

### 关键代码位置

| 组件 | 文件 | 说明 |
|------|------|------|
| 下单入口 | `trade-core/.../feign/TradeClientImpl.java` | `POST /coreFeign/trade/createOrder` |
| A/B 路由判断 | `trade-core/.../service/impl/OrdersServiceImpl.java` | `saveTradeData()` 后检查 `bookType` |
| 飞单 Feign | `trade-market-api/.../feign/IHedgeClient.java` | `POST /tradeMarket/hedge/submit` |
| 对冲接口 | `trade-market/.../api/LpApiController.java` | 分发到对应 LP 服务 |
| 回调接口 | `trade-core/.../feign/OrdersClientImpl.java` | `POST /coreFeign/orders/lpCallback` |
| 回报监听器 | `trade-market/.../service/impl/LpResultListenerImpl.java` | 解析 ExecutionReport |
| OZ 发单 | `trade-quote-onezero/.../market/StreamInitiator.java` | `sendOrder()` + `onMessage(ExecutionReport)` |
| PXM 发单 | `trade-quote-primexm/.../market/StreamInitiator.java` | `sendOrder()` + `onMessage(ExecutionReport)` |

---

## 二、行情源

### 支持的行情源

| 行情源 | 枚举 | 实现类 | 协议 | 说明 |
|--------|------|--------|------|------|
| **OneZero** | `ONEZERO` | `OnezeroMarketServiceImpl` | FIX 4.4 | 行情 + 交易双通道 |
| **PrimexM** | `PRIMEXM` | `PrimexmMarketServiceImpl` | FIX 4.4 | `MassQuote` + `MarketDataSnapshot` |
| **MT5** | `MT5` | `Mt5MarketServiceImpl` | MT5 API | `MT5API.Subscribe()` 接收 tick |
| Binance | `BINANCE` | `BinanceMarketServiceImpl` | WebSocket | 加密货币现货行情 |

激活的行情源由 **Nacos** 中 `trade-market` 服务配置决定。

### IDsMarketService 接口

```java
// 连接管理
void startConnect(String quoteSourceCode);
void reConnect(String quoteSourceCode);
void closeConnect(String quoteSourceCode);
Boolean isConnect(String quoteSourceCode);
// 行情订阅
void subSymbol(String quoteSourceCode, String symbol);
void subAllSymbol(String quoteSourceCode);
void unsubSymbol(String quoteSourceCode, String symbol);
void unsubAllSymbol(String quoteSourceCode);
// A-Book 下单（default 抛 UnsupportedOperationException，OZ/PXM 各自 override）
default String placeOrder(HedgeOrderVO vo);       // NewOrderSingle (D)
default boolean cancelOrder(HedgeCancelVO vo);    // OrderCancelRequest (F)
// LP 产品查询
default List<String> querySymbols(String quoteSourceCode); // 来自 SecurityList (y)
```

### 行情链路

```
LP（OZ / PXM / MT5 / Binance）
   │ FIX / WS / API
   ▼
trade-market（QuoteSourceServiceImpl 工厂路由）
   ├── OnezeroMarketServiceImpl  — FIX 行情
   ├── PrimexmMarketServiceImpl  — FIX MassQuote 解析
   ├── Mt5MarketServiceImpl      — MT5 tick 接收
   └── BinanceMarketServiceImpl  — WS 行情
   │
   ▼
MarketServiceImpl（过滤 + 加点差 + 加权合并）
   │
   ▼
Redis（MARKET_SPREAD_PRICE、MARKET_SPREAD_DEPTH）
   │
   ▼
trade-core 下单时读取报价
```

---

## 三、OneZero（OZ）— 行情 + 交易双通道

### FIX 会话架构

OneZero 使用两条独立的 FIX 4.4 会话：

| 会话 | SenderCompID | TargetCompID | 端口 | 用途 |
|------|-------------|--------------|------|------|
| **Quote** | `Decode_UAT_Q` | `Onezero_UAT_Q` | 10319 | 行情订阅（MarketData） |
| **Trade** | `Decode_UAT_T` | `Onezero_UAT_T` | 10320 | 交易执行（NewOrderSingle / ExecutionReport） |

- LP 端点（UAT）：`taker-conformance-uat.onezero.com` → `147.160.254.6`
- 传输层：`TLS 1.2`（`SocketUseSSL=Y, UseSNI=Y, EnabledProtocols=TLSv1.2`）
- 会话配置类：`trade-quote-onezero/.../conf/SessionSettings.java`

### ⚠️ 重要：同一 CompID Pair 只允许一个并发连接

**OZ FIX 协议规定：同一个 `SenderCompID → TargetCompID` pair 在同一时刻只允许一个并发连接。**

- 若已有客户端以 `Decode_UAT_Q → Onezero_UAT_Q` 登录，再发起第二个相同 CompID 的 Logon，LP 会**立即关闭新连接（END_OF_STREAM），不返回任何 Logout 消息**。
- 例如：decode-projects 的 Go 服务（pushgw VTS Java 服务使用的是**同一套 UAT CompID**，两者不能同时运行。

**排查命令**（通过跳板机查看 LP 侧活跃连接）：

```bash
ssh -i ~/.ssh/id_ed25519_vts ec2-user@13.215.120.134 \
  "netstat -tn 2>/dev/null | grep -E '10319|10320'"
# ESTABLISHED = 有其他客户端正在占用该通道
# TIME_WAIT   = 最近断开，LP 尚未完全释放连接
```

**解决方案**：

1. 停止已连接的其他服务，再启动本服务。
2. 向 OneZero 申请第二套 UAT CompID（如 `Decode_UAT_Q2 / Onezero_UAT_Q2`），VTS 与 bifu 各用一套。
3. 统一由单一服务接入 LP，其他服务通过内部接口消费行情。

### OZ FIX 4.4 Taker API 能力

参考文档：`docs/onezero-fix-4.4-taker-api-zh.md`（ESP 1.16.3）

| 功能模块 | FIX 消息类型 |
|----------|-------------|
| **行情订阅** | `MarketDataRequest (V)` → `MarketDataSnapshotFullRefresh (W)` / `MarketDataIncrementalRefresh (X)` |
| **报价取消** | `QuoteCancel (Z)` |
| **新建单（飞单）** | `NewOrderSingle (D)` |
| **执行回报** | `ExecutionReport (8)` |
| **撤单** | `OrderCancelRequest (F)` → `ExecutionReport (8)` / `OrderCancelReject (9)` |
| **产品查询** | `SecurityListRequest (x)` → `SecurityList (y)` |

### OZ 支持的订单类型

| 订单类型（OrdType=40） | 有效期（TimeInForce=59） | 说明 |
|----------------------|------------------------|------|
| `1` Market | `3` IOC / `4` FOK | 市价单，立即成交或取消/全部成交 |
| `2` Limit | `0` Day / `1` GTC / `3` IOC / `4` FOK | 限价单 |
| `D` Previously Quoted | `3` IOC / `4` FOK | 基于 ESP 报价的限价市价单（推荐） |

### OZ NewOrderSingle 关键字段

```
8=FIX.4.4|35=D|49=SENDER|56=TARGET|
11=<ClOrdID>|54=1|55=EURUSD|38=100000|40=D|
44=<ESP报价价格>|59=3|126=<到期时间>|
132=<BidPx>|133=<OfferPx>|
```

### OZ ExecutionReport 关键字段

| Tag | 字段名 | 说明 |
|-----|--------|------|
| 37 | OrderID | LP 分配的订单 ID |
| 39 | OrdStatus | `0`=New, `1`=PartialFill, `2`=Filled, `8`=Rejected |
| 150 | ExecType | `0`=New, `2`=Fill, `F`=Trade（部分 LP 扩展）, `1`=PartialFill, `8`=Rejected |
| 31 | LastPx | 成交价格 |
| 32 | LastQty | 成交数量 |
| 58 | Text | 拒绝原因文本 |

---

## 四、PrimexM（PXM）能力对比

| 能力 | PrimexM | OneZero |
|------|---------|---------|
| 行情数据（Market Data） | `MassQuote` + `MarketDataSnapshot` | `MarketDataSnapshot` + `IncrementalRefresh` |
| 增量行情 | `MassQuote`（FIX 4.4 扩展） | `MarketDataIncrementalRefresh (X)` |
| ESP 报价通道 | 支持 | 支持 |
| **新建单（飞单/对冲）** | `NewOrderSingle (D)` | `NewOrderSingle (D)` |
| **成交回报** | `ExecutionReport (8)` | `ExecutionReport (8)` |
| **撤单** | `OrderCancelRequest (F)` | `OrderCancelRequest (F)` |
| **产品查询** | `SecurityListRequest (x)` | `SecurityListRequest (x)` |
| CompID 并发限制 | 同上 | 同一 pair 只允许 1 个并发连接 |

---

## 五、A-Book 飞单实现细节

### 5.1 路由与状态

真实账户按每条内部成交记录核算。新开仓时，品种配置优先于账户组配置，实际成交量、交易源和合约大小写入开仓批次。A-Book 开仓缺少 LP 编码时，成交入账事务回滚。平仓沿用原开仓批次的配置。B-Book 批次参与内部平仓分配，只有 A-Book 批次产生 LP 委托。交易源编码对应具体可交易实例的 `code`。

限价单、停损挂单和市价单共用成交入账事务。挂单触价后由核心重新检查可成交量。每一笔实际成交单独登记，撤销剩余委托不会创建对冲。净额反手按内部 OUT 和 IN 两条成交分别平旧仓和开新仓。

平仓按同一持仓、相反方向的开仓批次先进先出分配，使用开仓时的 LP。手动平仓、止盈、止损和强平共用这条路径。可提交的反向数量受原 LP 累计成交量和已经预留的反向数量约束。开仓回报晚于内部平仓时，回报入账会再次计算可对冲的平仓量。

成交与待发送记录同事务提交。后台按对冲单 ID 领取待发送记录，经 `/tradeMarket/hedge/submit` 发送，使用固定 ClOrdID 对账。调用超时或进程在领取后退出时保留全部预留量。LP 明确拒绝、撤销或过期且回报提供有效累计成交量后，仅保留已成交量。每个平仓分配最多自动补发一次剩余量，仍有缺口时记录批次、成交记录及待核对手数。上线切换前应对存量未平仓位与 LP 对账；迁移只建表，不推算历史 LP 成交量。

数据库字段 `trade_orders.hedge_status` 为数字。`0` 未发起，`1` 已发送，`2` 全成，`3` 被拒，`4` 部分成交，`6` 撤销或过期，`7` 发送结果待核对，`8` 部分成交后余量撤销。撤单拒绝仅记录回报，原订单仍按成交回报推进。

### 5.2 LP 发单与执行回报

| 适配器 | 下单方式 | FIX 数量 |
|--------|---------|----------|
| OneZero | 正价格为限价 IOC，无价格为市价 IOC | 实际成交手数 × 品种合约大小；外汇为基础货币数量 |
| PrimexM | Previously Quoted + IOC | 沿用当前适配器的手数口径，按 LP 合约验收 |

收到部分成交时保留原 ClOrdID，等待同一订单的后续成交、撤销或过期。余量不会在原单仍可能成交时自动重发。撤单回报携带新的 ClOrdID 时，使用 OrigClOrdID 关联原单。回报通过 `/coreFeign/orders/lpCallback` 更新原订单。FIX 会话重启后的回报重放、未确认单对账和 LP 各品种的数量单位须在 UAT 验收。

同一内部订单分批对冲时，每笔 LP 委托都有独立的 `ClOrdID`。按内部订单号撤单只适用于该 LP 会话中恰有一笔在途委托的情况；有多笔时，调用方须指定要撤的 `ClOrdID`。

`trade-market` 收到 LP 执行回报后，先提交到 `trade_lp_report_delivery`。后台按关联标识顺序投递到 `trade-core`，失败时退避重试，进程恢复后可重新领取过期租约。该机制从首次写表成功起提供持久化保障。若首次写表即失败，须依 FIX 会话重放或 LP 成交清单对账恢复。

### 5.6 B-Book 订单失败（FAIL）与对冲无关

VTS 中的 `OrderStatus.FAIL` 是**订单内部执行失败**，与 A-Book / LP 无关：

| 检查点 | 错误码 |
|--------|--------|
| 行情刷新超过 `quotationDelay` 秒 | `core.market_delay_pause_trade` |
| 账户保证金不足 | `core.margin_insufficient` |
| Redis 中无报价（价格为 null） | `validate.get_price_failed` |
| 当前时间不在交易时间段内 | `tradeTimeValidate` |
| 品种交易许可为 DISABLED | `core.symbol_prohibit_trade` |

---

## 六、License 系统说明（与 LP 对冲无关）

VTS 项目内置的 `blade-license` 和 `blade-license-admin` 是 **VTS 向经纪商客户提供的 SaaS 授权管理系统**，VTS 自身服务启动不受此 license 限制：

| 证据 | 说明 |
|------|------|
| 无 `@LicenseStartupCheck` 注解 | 所有业务服务启动类均无此注解 |
| 启动校验注释掉 | `LicenseStartupCheckRunner.java` 中 `REMOTE_CHECK_LICENSE` 分支已注释 |

---

## 七、租户（Tenant）说明

| 概念 | 说明 |
|------|------|
| `tenantId` | 每个租户（经纪商）有唯一 ID，所有业务数据均带 `tenant_id` 字段 |
| 隔离方式 | 共享数据库 + 行级隔离（`TenantEntity` 基类自动注入 `tenant_id` + 过滤） |
| 超级管理员 | `tenantId = "000000"`，可查询所有租户数据 |
| Nacos namespace | 开发：`vts-dev`，生产：`vts-prod` |
| 认证授权 | `blade-auth` 颁发含 `tenantId` 的 JWT，网关转发时自动透传 |

---

## 附：功能说明

| 功能 | 说明 |
|------|------|
| 开仓飞单 | `MARKET_ORDER + A_BOOK` → `NewOrderSingle (D)` |
| 平仓飞单 | 按平仓方向和实际成交量提交，轧差以 LP 回报为准 |
| 撤单（OrderCancelRequest） | `HedgeCancelVO` → `StreamInitiator.cancelOrder()` |
| 部分成交回报 | 保留原单关联，等待后续成交或余量撤销回报 |
| ExecType 兼容性 | `F` 按 `OrdStatus` 区分部分和全部成交，兼容 `1` / `2` |
| 品种维度 A/B 配置 | `SymbolsEntity.bookType`，优先于账户组配置 |
| 对冲报表 | `operationApi/hedge/report`，查 `WHERE lp_name IS NOT NULL` |
