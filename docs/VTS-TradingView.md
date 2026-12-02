# VTS TradingView 模块说明

## 一、模块定位

`vts-tradingview` 是 VTS 的专业行情图表模块，主要负责：

- 展示历史 K 线和实时行情
- 提供分钟、小时、日、周、月等图表周期
- 提供 MA、MACD 等技术指标
- 支持画线、图表类型切换、主题和涨跌颜色配置
- 根据品种、账户组和行情行情源订阅报价
- 支持独立网页部署和 React Native WebView 离线加载

该模块属于**行情可视化层**，不负责账户、持仓、保证金校验和订单提交。

## 二、技术结构

`vts-tradingview` 使用以下主要技术：

| 类型 | 技术 |
| --- | --- |
| Web 框架 | Next.js 14、React 18、TypeScript |
| 状态管理 | MobX |
| 图表引擎 | TradingView Charting Library |
| HTTP 请求 | Axios |
| 实时通信 | Reconnecting WebSocket |
| 样式 | Sass |
| 部署方式 | Next.js 静态导出、Nginx、App WebView 离线包 |

主要入口：

- 页面入口：[vts-tradingview/src/pages/index.tsx](../vts-tradingview/src/pages/index.tsx)
- 全局初始化：[vts-tradingview/src/pages/_app.tsx](../vts-tradingview/src/pages/_app.tsx)
- 图表组件：[vts-tradingview/src/components/Tradingview/index.tsx](../vts-tradingview/src/components/Tradingview/index.tsx)
- Datafeed 实现：[vts-tradingview/src/components/Tradingview/datafeed.ts](../vts-tradingview/src/components/Tradingview/datafeed.ts)
- WebSocket 与历史 K 线：[vts-tradingview/src/stores/ws.ts](../vts-tradingview/src/stores/ws.ts)
- 运行配置：[vts-tradingview/public/platform/config.json](../vts-tradingview/public/platform/config.json)

## 三、核心功能

### 1. 品种解析

TradingView 在加载图表前需要获取品种描述、报价精度和行情源信息。模块通过 `trade-core` 查询品种详情：

```text
GET /api/trade-core/coreApi/symbols/symbol/detail
```

前端请求实现在 [datafeed.ts](../vts-tradingview/src/components/Tradingview/datafeed.ts)，后端入口位于 [SymbolsApiController.java](../trade-service/trade-core/src/main/java/org/trade/core/api/SymbolsApiController.java)。

### 2. 历史 K 线

TradingView Datafeed 的 `getBars` 方法通过 `trade-market` 获取历史 OHLC 数据：

```text
GET /api/trade-market/marketApi/kline/symbol/klineList?chart=true
```

请求按品种、周期、数量和截止时间分页。响应 bars 包含原始桶起点、OHLC 和图表显示时间，buckets 提供实时行情的周期边界。日、周、月的标签取品种交易日期的 UTC 零点。分页使用原始桶起点。原 klineList 接口继续提供五列行情。

相关实现：

- 前端：[vts-tradingview/src/stores/ws.ts](../vts-tradingview/src/stores/ws.ts)
- 后端：[KlineApiController.java](../trade-service/trade-market/src/main/java/org/trade/market/api/KlineApiController.java)

### 3. 实时行情

模块通过 WebSocket 订阅实时报价。订阅主题根据业务场景分为账户组品种和原始行情源品种两类：

```text
/000000/symbol/{symbol}/{accountGroupId}
/000000/symbol/{quoteSourceCode}/{quoteSourceSymbol}
```

收到报价后，前端使用买价更新当前 K 线的开盘价、最高价、最低价和收盘价，并调用 TradingView 的实时回调刷新图表。

相关实现：

- 前端行情处理：[vts-tradingview/src/stores/ws.ts](../vts-tradingview/src/stores/ws.ts)
- 后端行情推送：[SymbolService.java](../trade-service/trade-websocket/src/main/java/org/trade/websocket/topicservice/SymbolService.java)

### 4. 图表交互

模块提供以下图表能力：

- 常用分钟周期以及日、周、月周期
- K 线、折线等图表类型切换
- 绘图工具和技术指标
- MA 和 MACD 默认指标
- 深色、浅色主题
- 涨跌颜色配置
- 品种切换、时区和水印配置
- 移动端工具栏及手势兼容

App WebView 模式还可以通过 `message` 事件接收原生应用发送的 `syncQuote` 和 `changeSymbol` 指令。

## 四、数据链路

```mermaid
flowchart LR
    TV[TradingView 图表]
    Core[trade-core]
    Market[trade-market]
    Redis[(Redis)]
    DB[(数据库)]
    WS[trade-websocket]
    Quote[行情行情源]

    TV -->|查询品种信息| Core
    TV -->|查询历史 K 线| Market
    Market --> Redis
    Market --> DB
    Quote --> WS
    WS -->|WebSocket 实时报价| TV
```

整体流程如下：

1. 图表通过 `trade-core` 获取品种名称、精度和行情源信息。
2. 图表通过 `trade-market` 获取指定周期的历史 K 线。
3. `trade-websocket` 接收行情源报价并推送给前端。
4. 前端将报价合成为当前周期 K 线并实时刷新 TradingView。

## 五、与 vts-client 的关系

当前工程存在两套同源实现：

### 独立模块

[vts-tradingview](../vts-tradingview) 可以构建为独立静态站点，适用于：

- 独立 TradingView 域名部署
- 原生 App WebView 加载
- App 离线资源包

### 客户端内置模块

`vts-client` 已内置 TradingView 组件，Web 和 H5 交易页面直接使用该组件，不再依赖独立站点 iframe：

- 内置组件：[vts-client/src/components/Web/Tradingview](../vts-client/src/components/Web/Tradingview)
- PC 交易页：[vts-client/src/pages/web/trade/comp/Center/index.tsx](../vts-client/src/pages/web/trade/comp/Center/index.tsx)
- 移动端 K 线页：[vts-client/src/pages/webapp/pages/Quote/KLine/index.tsx](../vts-client/src/pages/webapp/pages/Quote/KLine/index.tsx)

因此，当前可以将两者理解为：

| 实现 | 主要场景 |
| --- | --- |
| `vts-client` 内置 TradingView | Web、H5 交易页面 |
| 独立 `vts-tradingview` | 独立域名、原生 App WebView、离线包 |

## 六、与下单功能的边界

TradingView 只展示行情和图表，不直接提交订单。

移动端交易页面虽然同时展示图表和买卖操作，但两者是同级功能：

```mermaid
flowchart LR
    Page[交易页面]
    Chart[TradingView 行情图表]
    Order[买入/卖出组件]
    Core[trade-core 订单接口]

    Page --> Chart
    Page --> Order
    Order -->|createOrder| Core
```

下单链路为：

```text
vts-client
  -> POST /api/trade-core/coreApi/orders/createOrder
  -> trade-core OrdersApiController
  -> 市价单或限价单业务处理
```

相关代码：

- 前端下单 Hook：[vts-client/src/pages/webapp/hooks/trade/useSubmitOrder.ts](../vts-client/src/pages/webapp/hooks/trade/useSubmitOrder.ts)
- 前端订单 API：[vts-client/src/services/api/tradeCore/order/index.ts](../vts-client/src/services/api/tradeCore/order/index.ts)
- 后端订单入口：[OrdersApiController.java](../trade-service/trade-core/src/main/java/org/trade/core/api/OrdersApiController.java)

图表和下单功能会共享当前品种、账户组和实时行情上下文，但职责明确分离：

| TradingView | 订单系统 |
| --- | --- |
| 品种和行情展示 | 买入、卖出、挂单 |
| 历史与实时 K 线 | 订单参数校验 |
| 技术指标和绘图 | 保证金计算 |
| 图表周期和主题 | 订单提交与持仓管理 |

## 七、总结

`vts-tradingview` 是 VTS 的行情可视化模块，核心职责是把 `trade-core` 的品种信息、`trade-market` 的历史 K 线和 `trade-websocket` 的实时行情整合为 TradingView 图表。

它不承担交易执行职责。实际买卖和订单处理由 `vts-client` 调用 `trade-core` 完成。
