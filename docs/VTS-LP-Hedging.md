# VTS LP 对冲（飞单）架构说明

> 最后更新：2026-04-02

---

## 一、当前状态：纯 B-Book（无飞单）

VTS 目前是**完全内化的撮合引擎（B-Book）**，客户订单在系统内部直接成交，不路由到任何外部流动性提供商（LP）。

```
客户下单
   │
   ▼
trade-core（内部引擎）
   ├── 从 Redis 读取报价（bid/ask + 点差）
   ├── 校验保证金、交易时间、品种状态
   ├── 生成 OrdersEntity（成交记录）
   └── 生成 BagOrderEntity（持仓头寸）

❌ 无 A-Book 路由，无 NewOrderSingle 发往任何 LP
```

### B-Book 的关键代码位置

| 组件 | 文件 | 说明 |
|------|------|------|
| 下单入口 | `trade-core/.../feign/TradeClientImpl.java` | `POST /tradeClient/createOrder` |
| 内部成交 | `trade-core/.../service/impl/OrdersServiceImpl.java` | 加锁 → 读价 → 校验 → 成交 |
| 成交记录 | `trade-core/.../service/impl/TradeServiceImpl.java` | 生成 `tradeRecords` |
| 从 Redis 读价 | `trade-core/.../serviceUtils/impl/RedisServiceImpl.java` | `MARKET_SPREAD_PRICE` hash |
| 飞单（FAIL）触发 | `trade-core/.../mq/TradeOrderQueueHandler.java` | 内部异常 → `OrderStatus.FAIL` |

### 飞单（FAIL）状态触发原因

VTS 中的"飞单"含义为**订单执行失败**，并非对冲路由，触发条件如下：

| 检查点 | 错误码 |
|--------|--------|
| 行情刷新超过 `quotationDelay` 秒（行情过期） | `core.market_delay_pause_trade` |
| 账户保证金不足 | `core.margin_insufficient` |
| Redis 中无报价（价格为 null） | `validate.get_price_failed` |
| 当前时间不在交易时间段内 | `tradeTimeValidate` |
| 品种交易许可为 DISABLED | `core.symbol_prohibit_trade` |

---

## 二、行情数据源现状

虽然 VTS 不进行 A-Book 路由，但**行情数据**由外部 LP 提供，通过 `trade-market` 服务接入后写入 Redis。

### IDsMarketService 接口（仅行情，无下单）

```java
void startConnect(String datasource);
void reConnect(String datasource);
void closeConnect(String datasource);
Boolean isConnect(String datasource);
void subSymbol(String datasource, String symbol);
void subAllSymbol(String datasource);
void unsubSymbol(String datasource, String symbol);
void unsubAllSymbol(String datasource);
// ❌ 无 placeOrder / sendOrder / closeOrder
```

### 支持的行情数据源

| 数据源 | 枚举 | 实现类 | 协议 | 说明 |
|--------|------|--------|------|------|
| **PrimexM** | `PRIMEXM` | `PrimexmMarketServiceImpl` | FIX 4.4 | 使用 QuickFIX/J，接收 `MassQuote` + `MarketDataSnapshotFullRefresh` |
| **MT5** | `MT5` | `Mt5MarketServiceImpl` | MT5 API | 通过 `MT5API.Subscribe()` 接收 tick |
| Binance | `BINANCE` | `BinanceMarketServiceImpl` | WebSocket | 加密货币现货行情 |
| Huobi | `HUOBI` | `HuobiMarketServiceImpl` | WebSocket | 加密货币现货行情 |

激活的数据源由 **Nacos** 中 `trade-market` 服务配置决定（`datasource` 相关字段）。

### 行情链路

```
LP（PXM / MT5 / Binance / Huobi）
   │ FIX / WS / API
   ▼
trade-market（DatasourceServiceImpl 工厂路由）
   ├── PrimexmMarketServiceImpl  — FIX MassQuote 解析
   ├── Mt5MarketServiceImpl      — MT5 tick 接收
   ├── BinanceMarketServiceImpl  — WS 行情
   └── HuobiMarketServiceImpl    — WS 行情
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

## 三、OneZero（OZ）— 同时支持行情和交易

OneZero 是 VTS 规划的另一个 LP 连接，与 PrimexM 的区别在于：**OneZero 同时提供行情数据通道和交易执行通道**。

### OneZero FIX 4.4 Taker API 能力

参考文档：`docs/onezero-fix-4.4-taker-api-zh.md`（ESP 1.16.3）

| 功能模块 | FIX 消息类型 | 说明 |
|----------|-------------|------|
| **行情订阅** | `MarketDataRequest (V)` → `MarketDataSnapshotFullRefresh (W)` / `MarketDataIncrementalRefresh (X)` | 全量 + 增量行情更新 |
| **报价取消** | `QuoteCancel (Z)` | 取消现有报价订阅 |
| **新建单** | `NewOrderSingle (D)` | 市价单、限价单、IOC、FOK |
| **执行回报** | `ExecutionReport (8)` | 成交确认、拒绝回报 |
| **撤单** | `OrderCancelRequest (F)` → `ExecutionReport (8)` / `OrderCancelReject (9)` | 撤销未成交挂单 |
| **产品查询** | `SecurityListRequest (x)` → `SecurityList (y)` | 品种列表和合约信息 |

### OneZero 支持的订单类型

| 订单类型（OrdType=40） | 有效期（TimeInForce=59） | 说明 |
|----------------------|------------------------|------|
| `1` Market | `3` IOC / `4` FOK | 市价单，立即成交或取消/全部成交 |
| `2` Limit | `0` Day / `1` GTC / `3` IOC / `4` FOK | 限价单 |
| `D` Previously Quoted | `3` IOC / `4` FOK | 基于 ESP 报价的限价市价单（推荐用于 Taker） |

### OneZero NewOrderSingle 关键字段示例

```
8=FIX.4.4|35=D|49=SENDER|56=TARGET|
11=<ClOrdID>|54=1|55=EURUSD|38=100000|40=D|
44=<ESP报价价格>|59=3|126=<到期时间>|
132=<BidPx>|133=<OfferPx>|
```

### OneZero ExecutionReport 关键字段

| Tag | 字段名 | 说明 |
|-----|--------|------|
| 37 | OrderID | LP 分配的订单 ID |
| 39 | OrdStatus | `0`=New, `1`=PartialFill, `2`=Filled, `8`=Rejected |
| 150 | ExecType | `0`=New, `F`=Trade（成交）, `8`=Rejected |
| 31 | LastPx | 成交价格 |
| 32 | LastQty | 成交数量 |
| 58 | Text | 拒绝原因文本 |

---

## 四、PrimexM（PXM）对比 OneZero

| 能力 | PrimexM (VTS 当前) | OneZero |
|------|-------------------|---------|
| 行情数据（Market Data） | ✅ `MassQuote` + `MarketDataSnapshot` | ✅ `MarketDataSnapshot` + `IncrementalRefresh` |
| 增量行情 | ✅ `MassQuote`（FIX 4.4 扩展） | ✅ `MarketDataIncrementalRefresh (X)` |
| ESP 报价通道 | ✅ | ✅ |
| **新建单（飞单/对冲）** | ❌ 未实现 | ✅ `NewOrderSingle (D)` |
| **成交回报** | ❌ 未实现 | ✅ `ExecutionReport (8)` |
| **撤单** | ❌ 未实现 | ✅ `OrderCancelRequest (F)` |
| 产品查询 | ❌ 未实现 | ✅ `SecurityListRequest (x)` |

---

## 五、增加 A-Book 飞单能力（开发规划）

若需在 VTS 中实现将客户订单对冲到 LP（A-Book 路由），需要以下改造：

### 5.1 数据源层（ds-primexm-jar 或新建 ds-onezero-jar）

**Option A：扩展 PXM jar（如 PXM 支持交易通道）**

在 `PrimexmMarketServiceImpl` 和 `StreamInitiator` 中增加：

```java
// 1. StreamInitiator 增加发送 NewOrderSingle
public String placeOrder(String clOrdId, String symbol, String side,
                          double qty, double price, String ordType) {
    Message newOrder = new NewOrderSingle();
    newOrder.setField(new ClOrdID(clOrdId));
    newOrder.setField(new Symbol(symbol));
    newOrder.setField(new Side(side.equals("BUY") ? Side.BUY : Side.SELL));
    newOrder.setField(new OrderQty(qty));
    newOrder.setField(new Price(price));
    newOrder.setField(new OrdType(OrdType.PREVIOUSLY_QUOTED));  // Type D
    newOrder.setField(new TimeInForce(TimeInForce.IMMEDIATE_OR_CANCEL));
    Session.sendToTarget(newOrder, sessionID);
    return clOrdId;
}

// 2. onMessage(ExecutionReport, SessionID) 处理成交回报
@Override
public void onMessage(ExecutionReport message, SessionID sessionID) {
    char execType = message.getExecType().getValue();       // Tag 150
    if (execType == ExecType.TRADE) {
        String orderId = message.getOrderID().getValue();   // Tag 37
        double lastPx  = message.getLastPx().getValue();    // Tag 31
        // 回调通知 trade-core 成交完成
    } else if (execType == ExecType.REJECTED) {
        String reason = message.getText().getValue();       // Tag 58
        // 通知 trade-core 订单被拒绝 → 触发 OrderStatus.FAIL
    }
}
```

**Option B：新建 ds-onezero-jar**

参考 `ds-primexm-jar` 结构，创建独立模块，实现 OneZero FIX 4.4 Taker API 的完整行情 + 交易双通道。

### 5.2 接口层扩展（IDsMarketService）

```java
// 新增下单接口
String placeOrder(String datasource, OrderRequest request);
void   closeOrder(String datasource, String lpOrderId, String symbol, double qty);
void   cancelOrder(String datasource, String clOrdId);

// 成交回报回调
void   onExecutionReport(String datasource, ExecutionReportEvent event);
```

### 5.3 实体层（OrdersEntity）

需增加 LP 对冲相关字段：

```sql
ALTER TABLE trade_orders ADD COLUMN lp_order_id    VARCHAR(64) COMMENT 'LP 分配的订单 ID（Tag 37）';
ALTER TABLE trade_orders ADD COLUMN lp_name        VARCHAR(32) COMMENT 'LP 名称（ONEZERO/PRIMEXM）';
ALTER TABLE trade_orders ADD COLUMN hedge_status   TINYINT     COMMENT '对冲状态: 0=未对冲, 1=已发送, 2=已成交, 3=拒绝';
ALTER TABLE trade_orders ADD COLUMN lp_exec_price  DECIMAL(20,6) COMMENT 'LP 成交价格';
ALTER TABLE trade_orders ADD COLUMN lp_response    TEXT        COMMENT 'LP 原始回报内容';
```

### 5.4 业务层路由（trade-core）

在 `OrdersServiceImpl#tradeOrder()` 中增加 A/B-Book 路由判断：

```java
// 根据账户组配置决定路由
if (accountGroup.getBookType() == BookType.A_BOOK) {
    // A-Book: 发往 LP
    String clOrdId = dsMarketService.placeOrder(datasource, orderRequest);
    order.setHedgeStatus(HedgeStatus.SENT);
    order.setLpName(datasource);
    // 等待 ExecutionReport 回调后更新状态
} else {
    // B-Book: 内部成交（当前逻辑）
    tradeService.tradeRecordsCreate(...);
}
```

### 改造优先级建议

| 步骤 | 优先级 | 工作量 |
|------|--------|--------|
| 1. 新建 ds-onezero-jar（行情通道） | 高 | 中（参考 ds-primexm-jar） |
| 2. ds-onezero-jar 增加交易通道 | 高 | 中（参考本文 §5.1） |
| 3. OrdersEntity 增加 LP 字段 + Migration | 高 | 低 |
| 4. IDsMarketService 接口扩展 | 高 | 低 |
| 5. trade-core A/B-Book 路由逻辑 | 高 | 高 |
| 6. 账户组 BookType 配置（Nacos/DB） | 中 | 低 |
| 7. trade-operation 对冲报表 | 低 | 中 |

---

## 六、License 系统说明（澄清）

> 与 LP 对冲无关，此处记录以消除误解。

VTS 项目内置的 `blade-license` 和 `blade-license-admin` 模块是**VTS 向其客户（经纪商）提供的 SaaS 授权管理系统**，用于管理经纪商使用 VTS 平台的授权许可。

**VTS 自身的服务不受此 license 限制**，原因如下：

| 证据 | 说明 |
|------|------|
| 无 `@LicenseStartupCheck` 注解 | 所有业务服务启动类均无此注解，服务启动不做 license 校验 |
| 启动校验注释掉 | `LicenseStartupCheckRunner.java` 中 `REMOTE_CHECK_LICENSE` 分支已注释 |
| `blade-license` 自身也注释 | `blade-license` 启动类上的 `//@LicenseStartupCheck` 也是注释状态 |

---

## 七、租户（Tenant）说明

VTS 使用 BladeX 的多租户体系，由 `blade-system` 管理。

| 概念 | 说明 |
|------|------|
| `tenantId` | 每个租户（经纪商）有唯一 ID，所有业务数据均带 `tenant_id` 字段 |
| 隔离方式 | 共享数据库 + 行级隔离（`TenantEntity` 基类自动注入 `tenant_id` + 过滤） |
| 超级管理员 | `tenantId = "000000"`，可查询所有租户数据（跳过行级过滤） |
| Nacos namespace | 每个环境独立命名空间（开发：`vts-dev`，生产：`vts-prod`） |
| 认证授权 | `blade-auth` 颁发含 `tenantId` 的 JWT，网关（`blade-gateway`）转发时自动透传 |
