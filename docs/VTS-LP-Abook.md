# VTS LP 对冲（飞单）架构说明

> 最后更新：2026-04-15

---

## 一、总体架构

### 功能现状

| 功能 | 状态 |
|------|------|
| A-Book 飞单（开仓 + 平仓） | ✅ 已实现 |
| OZ / PXM 行情接入 | ✅ 已实现 |
| 部分成交（PartialFill）重发 | ✅ 已实现 |
| 撤单（OrderCancelRequest） | ✅ 已实现 |
| 对冲报表（trade-operation） | ✅ 已实现 |
| 品种维度 A/B 配置 | ✅ 已实现 |

### A-Book 飞单完整链路

VTS 支持 **A-Book 对冲路由**：当账户组配置为 `A_BOOK` 时，客户订单在内部 B-Book 成交后，自动同步发往 LP（OneZero 或 PrimexM）进行对冲，执行回报异步回写到订单记录。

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
   ├── [B_BOOK] 直接返回 ✅（默认）
   │
   └── [A_BOOK] → IHedgeClient.submitHedge(HedgeOrderVO)
              │  POST /tradeMarket/hedge/submit
              ▼
        trade-market（HedgeApiController）
              │
              ├── OZ: OnezeroMarketServiceImpl.placeOrder()
              │       → StreamInitiator.sendOrder()
              │       → FIX NewOrderSingle (D) → OneZero
              │
              └── PXM: PrimexmMarketServiceImpl.placeOrder()
                      → StreamInitiator.sendOrder()
                      → FIX NewOrderSingle (D) → PrimexM

ExecutionReport (8) 回报 → IHedgeResultListener → HedgeResultListenerImpl
   → POST /coreFeign/orders/hedgeCallback → trade-core
   → 更新 OrdersEntity: lpOrderId, lpName, hedgeStatus, lpExecPrice
```

### 关键代码位置

| 组件 | 文件 | 说明 |
|------|------|------|
| 下单入口 | `trade-core/.../feign/TradeClientImpl.java` | `POST /tradeClient/createOrder` |
| A/B 路由判断 | `trade-core/.../service/impl/OrdersServiceImpl.java` | `saveTradeData()` 后检查 `bookType` |
| 飞单 Feign | `trade-market-api/.../feign/IHedgeClient.java` | `POST /tradeMarket/hedge/submit` |
| 对冲接口 | `trade-market/.../api/HedgeApiController.java` | 分发到对应 LP 服务 |
| 回调接口 | `trade-core/.../feign/OrdersClientImpl.java` | `POST /coreFeign/orders/hedgeCallback` |
| 回报监听器 | `trade-market/.../service/impl/HedgeResultListenerImpl.java` | 解析 ExecutionReport |
| OZ 发单 | `ds-onezero-jar/.../market/StreamInitiator.java` | `sendOrder()` + `onMessage(ExecutionReport)` |
| PXM 发单 | `ds-primexm-jar/.../market/StreamInitiator.java` | `sendOrder()` + `onMessage(ExecutionReport)` |

---

## 二、行情数据源

### 支持的数据源

| 数据源 | 枚举 | 实现类 | 协议 | 说明 |
|--------|------|--------|------|------|
| **OneZero** | `ONEZERO` | `OnezeroMarketServiceImpl` | FIX 4.4 | 行情 + 交易双通道 |
| **PrimexM** | `PRIMEXM` | `PrimexmMarketServiceImpl` | FIX 4.4 | `MassQuote` + `MarketDataSnapshot` |
| **MT5** | `MT5` | `Mt5MarketServiceImpl` | MT5 API | `MT5API.Subscribe()` 接收 tick |
| Binance | `BINANCE` | `BinanceMarketServiceImpl` | WebSocket | 加密货币现货行情 |

激活的数据源由 **Nacos** 中 `trade-market` 服务配置决定。

### IDsMarketService 接口

```java
// 连接管理
void startConnect(String datasource);
void reConnect(String datasource);
void closeConnect(String datasource);
Boolean isConnect(String datasource);
// 行情订阅
void subSymbol(String datasource, String symbol);
void subAllSymbol(String datasource);
void unsubSymbol(String datasource, String symbol);
void unsubAllSymbol(String datasource);
// A-Book 下单（default 抛 UnsupportedOperationException，OZ/PXM 各自 override）
default String placeOrder(HedgeOrderVO vo);       // NewOrderSingle (D)
default boolean cancelOrder(HedgeCancelVO vo);    // OrderCancelRequest (F)
// LP 产品查询
default List<String> querySymbols(String datasource); // 来自 SecurityList (y)
```

### 行情链路

```
LP（OZ / PXM / MT5 / Binance）
   │ FIX / WS / API
   ▼
trade-market（DatasourceServiceImpl 工厂路由）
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
- 会话配置类：`ds-onezero-jar/.../conf/SessionSettings.java`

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

| 功能模块 | FIX 消息类型 | VTS 状态 |
|----------|-------------|---------|
| **行情订阅** | `MarketDataRequest (V)` → `MarketDataSnapshotFullRefresh (W)` / `MarketDataIncrementalRefresh (X)` | ✅ 已实现 |
| **报价取消** | `QuoteCancel (Z)` | ✅ 已实现 |
| **新建单（飞单）** | `NewOrderSingle (D)` | ✅ 已实现 |
| **执行回报** | `ExecutionReport (8)` | ✅ 已实现 |
| **撤单** | `OrderCancelRequest (F)` → `ExecutionReport (8)` / `OrderCancelReject (9)` | ✅ 已实现 |
| **产品查询** | `SecurityListRequest (x)` → `SecurityList (y)` | ✅ 已实现 |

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
| 行情数据（Market Data） | ✅ `MassQuote` + `MarketDataSnapshot` | ✅ `MarketDataSnapshot` + `IncrementalRefresh` |
| 增量行情 | ✅ `MassQuote`（FIX 4.4 扩展） | ✅ `MarketDataIncrementalRefresh (X)` |
| ESP 报价通道 | ✅ | ✅ |
| **新建单（飞单/对冲）** | ✅ `NewOrderSingle (D)` | ✅ `NewOrderSingle (D)` |
| **成交回报** | ✅ `ExecutionReport (8)` | ✅ `ExecutionReport (8)` |
| **撤单** | ✅ `OrderCancelRequest (F)` | ✅ `OrderCancelRequest (F)` |
| **产品查询** | ✅ `SecurityListRequest (x)` | ✅ `SecurityListRequest (x)` |
| CompID 并发限制 | 同上 | 同一 pair 只允许 1 个并发连接 |

---

## 五、A-Book 飞单实现细节

### 5.1 数据库字段

```sql
-- 账户组字段
ALTER TABLE trade_account_group ADD COLUMN book_type       VARCHAR(1)  DEFAULT 'B' COMMENT 'B=B-Book, A=A-Book';
ALTER TABLE trade_account_group ADD COLUMN hedge_datasource VARCHAR(32) COMMENT '对冲数据源: ONEZERO / PRIMEXM';

-- 订单对冲字段
ALTER TABLE trade_orders ADD COLUMN lp_order_id   VARCHAR(64)   COMMENT 'LP 分配的订单 ID（Tag 37）';
ALTER TABLE trade_orders ADD COLUMN lp_name       VARCHAR(32)   COMMENT 'LP 名称（ONEZERO/PRIMEXM）';
ALTER TABLE trade_orders ADD COLUMN hedge_status  VARCHAR(16)   COMMENT '对冲状态: NONE/SENT/FILLED/REJECTED/PARTIAL';
ALTER TABLE trade_orders ADD COLUMN lp_exec_price DECIMAL(20,6) COMMENT 'LP 成交价格（Tag 31）';
ALTER TABLE trade_orders ADD COLUMN lp_response   TEXT          COMMENT 'LP 原始回报内容';
```

### 账户组配置

A/B Book 路由优先级：**品种级别 > 账户组级别**

| 配置层次 | 表 | 字段 | 说明 |
|---------|-----|------|------|
| 账户组级别 | `trade_account_group` | `book_type` = `B` / `A` | 账户组默认路由，`B`=B-Book（默认），`A`=A-Book |
| 账户组级别 | `trade_account_group` | `hedge_datasource` | 对冲 LP，如 `ONEZERO` / `PRIMEXM` |
| 品种级别（可覆盖） | `trade_symbols` | `book_type` | 不为空时优先于账户组设置 |
| 品种级别（可覆盖） | `trade_symbols` | `hedge_datasource` | 不为空时优先于账户组设置 |

**配置示例**（将 STP 账户组设为 A-Book + OneZero 对冲）：

```sql
UPDATE trade_account_group
SET book_type = 'A', hedge_datasource = 'ONEZERO'
WHERE group_code = 'stp_mt5_real';
```

### 5.2 新增枚举 / 实体字段

| 类 | 包 | 说明 |
|----|----|------|
| `BookType` | `trade-core-api/enums` | `B_BOOK` / `A_BOOK` |
| `HedgeStatus` | `trade-core-api/enums` | `NONE` / `SENT` / `FILLED` / `REJECTED` / `PARTIAL` |
| `AccountGroupEntity` | `trade-core-api/entity` | 新增 `bookType`、`hedgeDatasource` |
| `OrdersEntity` | `trade-core-api/entity` | 新增 `lpOrderId`、`lpName`、`hedgeStatus`、`lpExecPrice`、`lpResponse` |
| `HedgeCallbackDTO` | `trade-core-api/dto` | LP 回调数据传输对象 |
| `IOrdersClient` | `trade-core-api/feign` | 新增 `POST /coreFeign/orders/hedgeCallback` |
| `HedgeOrderVO` | `trade-market-api` | 飞单请求对象（orderId, symbol, buySell, qty, price, datasource） |
| `IHedgeClient` | `trade-market-api` | Feign 接口 → `POST /tradeMarket/hedge/submit` |
| `IHedgeResultListener` | `trade-market-api` | 回报回调接口 `onExecutionReport(...)` |

### 5.3 trade-core 路由逻辑

```java
// OrdersServiceImpl — 成交后判断 A/B Book（开仓和平仓均触发）
BookType effectiveBookType = (symConf != null && symConf.getBookType() != null)
    ? symConf.getBookType() : accountGroup.getBookType();  // 品种 > 账户组 fallback

if (BookType.A_BOOK.equals(effectiveBookType)
        && effectiveDatasource != null
        && order.getType() == OrderType.MARKET_ORDER) {
    order.setHedgeStatus(HedgeStatus.SENT);
    updateById(order);
    HedgeOrderVO hedgeVO = new HedgeOrderVO();
    hedgeVO.setDatasource(effectiveDatasource);
    hedgeVO.setOrderId(order.getId());
    hedgeVO.setSymbol(order.getSymbol());
    hedgeVO.setBuySell(order.getBuySell().name());  // 平仓方向与开仓相反
    hedgeVO.setQty(order.getOrderVolume());
    hedgeVO.setPrice(order.getTradePrice());
    hedgeClient.submitHedge(hedgeVO);  // 不阻塞客户响应
}
```

> **平仓飞单行为**：判断条件中没有 `executeOrderId == null` 过滤，平仓单同样触发飞单，方向取反。LP 双向均收到对冲单，头寸自动轧差（净持仓 = 0）。仅限 `MARKET_ORDER`，`LIMIT_ORDER` 不触发飞单。

### 5.4 ds-onezero-jar / ds-primexm-jar 发单实现

```java
// StreamInitiator.sendOrder() — 发 FIX NewOrderSingle
// clOrdId 格式："oz1-12345"；OrdType=D（Previously Quoted）+ TimeInForce=3（IOC）
public String sendOrder(HedgeOrderVO vo) {
    String clOrdId = datasource + "-" + clOrdSeq.incrementAndGet();
    clOrdToOrderId.put(clOrdId, vo.getOrderId());
    clOrdToVO.put(clOrdId, vo);
    orderIdToClOrdId.put(vo.getOrderId(), clOrdId);
    // 构建并发送 NewOrderSingle ...
    return clOrdId;
}

// StreamInitiator.onMessage(ExecutionReport) — 解析回报并回调
// ExecType '2'=Fill 或 'F'=Trade → hedgeStatus=2（FILLED）
// ExecType '8'=Rejected              → hedgeStatus=3（REJECTED）
// ExecType '1'=PartialFill           → hedgeStatus=4（PARTIAL），计算 remaining 重发
public void onMessage(ExecutionReport message, SessionID sessionID) {
    char execType = message.getExecType().getValue();
    if (execType == ExecType.FILL || execType == ExecType.TRADE) {
        listener.onExecutionReport(tradeOrderId, lpOrderId, clOrdId, execPrice, 2, null, raw);
    }
}
```

### 5.5 trade-market 实现层

```java
// HedgeApiController — POST /tradeMarket/hedge/submit
public R<String> submitHedge(@RequestBody HedgeOrderVO vo) {
    IDsMarketService svc = datasourceService.getDsMarketService(ds.getDsType());
    String clOrdId = svc.placeOrder(vo);
    return R.data(clOrdId);
}

// HedgeResultListenerImpl — 异步回传 ExecutionReport 到 trade-core
@Override
public void onExecutionReport(Long tradeOrderId, String lpOrderId, String clOrdId,
        BigDecimal execPrice, int hedgeStatus, String rejectReason, String rawMessage) {
    HedgeCallbackDTO dto = new HedgeCallbackDTO();
    dto.setOrderId(tradeOrderId);
    dto.setLpOrderId(lpOrderId);
    dto.setExecPrice(execPrice);
    dto.setHedgeStatus(hedgeStatus);
    dto.setRawResponse(rawMessage);
    ordersClient.hedgeCallback(dto);
}
```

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

## 附：已实现功能清单

| 功能 | 状态 | 说明 |
|------|------|------|
| 开仓飞单 | ✅ | `MARKET_ORDER + A_BOOK` → `NewOrderSingle (D)` |
| 平仓飞单 | ✅ | 同开仓路径，方向取反，LP 端轧差 |
| 撤单（OrderCancelRequest） | ✅ | `HedgeCancelVO` → `StreamInitiator.cancelOrder()` |
| 部分成交（PartialFill）重发 | ✅ | 检测 `ExecType.PARTIAL_FILL`，计算 remaining 重发 |
| ExecType 兼容性 | ✅ | `'2'=Fill` 和 `'F'=Trade` 均映射为 `FILLED` |
| 品种维度 A/B 配置 | ✅ | `SymbolsEntity.bookType`，优先于账户组配置 |
| 对冲报表 | ✅ | `operationApi/hedge/report`，查 `WHERE lp_name IS NOT NULL` |
