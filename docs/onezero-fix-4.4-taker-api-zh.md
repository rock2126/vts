# oneZero FIX 4.4 Taker API（ESP）— 中文参考文档

**机密与专有信息**

本文档所含全部信息均为 oneZero Financial Systems LLC 的专有信息，仅可在现有保密协议（NDA）框架下向 oneZero Financial Systems 的客户和合作伙伴分发、共享或披露。

---

## 目录

- [版本历史](#版本历史)
- [简介](#简介)
- [连接](#连接)
  - [系统架构图](#系统架构图)
  - [初始连接流程](#初始连接流程)
  - [凭证](#凭证)
  - [验证](#验证)
- [使用说明](#使用说明)
  - [FIX 版本](#fix-版本)
  - [非标准字段](#非标准字段)
  - [消息定义中的"必填"列](#消息定义中的必填列)
  - [FIX 字段顺序](#fix-字段顺序)
  - [连接保活要求](#连接保活要求)
  - [UTCTimestamp 格式](#utctimestamp-格式)
- [FIX 消息](#fix-消息)
  - [标准消息头](#标准消息头)
  - [登录（Logon）](#登录logon)
  - [心跳（Heartbeat）](#心跳heartbeat)
  - [测试请求（Test Request）](#测试请求test-request)
  - [重传请求（Resend Request）](#重传请求resend-request)
  - [拒绝（Reject）](#拒绝reject)
  - [登出（Logout）](#登出logout)
- [行情订阅（Quoting）](#行情订阅quoting)
  - [概述](#概述)
    - [全量刷新](#全量刷新)
    - [增量刷新](#增量刷新)
  - [行情数据请求（Market Data Request）](#行情数据请求market-data-request)
  - [行情数据请求拒绝（Market Data Request Reject）](#行情数据请求拒绝market-data-request-reject)
  - [行情快照全量刷新（Market Data Snapshot Full Refresh）](#行情快照全量刷新market-data-snapshot-full-refresh)
  - [行情增量刷新（Market Data Incremental Refresh）](#行情增量刷新market-data-incremental-refresh)
  - [报价取消（Quote Cancel）](#报价取消quote-cancel)
- [交易（Trading）](#交易trading)
  - [概述](#概述-1)
  - [订单类型与有效期行为矩阵](#订单类型与有效期行为矩阵)
  - [新建单（New Order Single）](#新建单new-order-single)
  - [执行回报（Execution Report）](#执行回报execution-report)
  - [撤单请求（Order Cancel Request）](#撤单请求order-cancel-request)
  - [撤单拒绝（Order Cancel Reject）](#撤单拒绝order-cancel-reject)
- [产品查询（Product Inquiries）](#产品查询product-inquiries)
  - [证券列表请求（Security List Request）](#证券列表请求security-list-request)
  - [证券列表（Security List）](#证券列表security-list)
- [公司行动（Corporate Actions）](#公司行动corporate-actions)
  - [证券状态（Security Status）](#证券状态security-status)
- [账户查询（Account Inquiries）](#账户查询account-inquiries)
  - [持仓查询说明](#持仓查询说明)
  - [持仓请求（Request For Positions）](#持仓请求request-for-positions)
  - [持仓请求确认（Request For Positions Ack）](#持仓请求确认request-for-positions-ack)
  - [持仓报告（Position Report）](#持仓报告position-report)
  - [保证金查询说明](#保证金查询说明)
  - [保证金查询（Collateral Inquiry）](#保证金查询collateral-inquiry)
  - [保证金查询确认（Collateral Inquiry Ack）](#保证金查询确认collateral-inquiry-ack)
  - [保证金报告（Collateral Report）](#保证金报告collateral-report)
- [附录 1：算法交易策略](#附录-1算法交易策略)

---

## 版本历史

| 日期 | API 版本 | 变更摘要 | Hub 版本 |
| --- | --- | --- | --- |
| <= 1.13.0 | <= 1.13.0 | 历史版本变更记录可联系 oneZero 获取。 | <= 8.6.0 |
| 2021-02-08 | 1.14.0 | 移除了对遗留 oneZero XML 管理 API 命令的支持，相关变更如下：<br><br>New Order Single (35=D)：<br>- 移除字段 XMLDataLen \<212\> 和 XMLData \<213\><br><br>XMLnonFIX (35=N)：<br>- 该消息类型不再受支持 | 9.0.0 |
| 2021-04-16 | 1.14.0 | Security Status (35=f)：<br>- 添加 LastPx \<31\> 以传递拆股后价格 | 9.0.0 |
| 2022-04-14 | 1.14.1 | 新增对 Market Data Incremental Refresh (35=X) 的支持。 | 9.5.0 |
| 2022-05-03 | 1.14.1 | Market Data Snapshot Full Refresh (35=W)：<br>- 优化了 QuoteEntryID \<299\> 的字段描述 | 9.5.0 |
| 2022-09-06 | 1.14.1 | 修正了 New Order Single (35=D) 字段表中 HandlInst \<21\> 被错误标记为必填的问题。 | 9.1.41, 9.5.17, 9.6.4 |
| 2023-03-30 | 1.14.1 | Market Data Request (35=V)：<br>- 更新文档，说明 MDUpdateType \<265\> 支持值 1。 | 9.5.0 |
| 2024-02-28 | 1.15.0 | Order Cancel Reject (35=9)：<br>- 更新 CxlRejReason \<102\> 文档，补充值 3 和 99。<br><br>多条消息类型字段类型修正（char 替代 int）：Side \<54\>、OrdType \<40\>、TimeInForce \<59\>、OrdStatus \<39\>、ExecType \<150\>、MDEntryType \<269\>、MDUpdateAction \<279\>、MDReqRejReason \<281\>、CxlRejReason \<102\>、PosReqResult \<728\>、PosReqStatus \<729\>、HandlInst \<21\>、SubscriptionRequestType \<263\>。<br><br>标准消息头：Timestamp \<52\> 类型更正为 UTCTimestamp。<br>Reject (35=3)：RefMsgType \<372\> 类型更正为 String。<br>Logout (35=5)：Text \<58\> 类型更正为 String。<br>Market Data Snapshot Full Refresh (35=W) / Quote Cancel (35=Z)：NoMDEntries \<268\>、NoQuoteEntries \<295\> 类型更正为 NumInGroup。<br>Request For Positions Ack (35=AO)：PosReqResult \<728\> 类型更正为 int。 | 4.4.0 |
| 2024-02-28 | 1.15.0 | 新增对券商风险管理交易的支持：<br><br>NewOrderSingle (35=D)：<br>- 添加 OZTakerPortfolioID \<33010\><br>- Account \<1\> 改为条件必填<br><br>文档样式、清晰度、可读性和语法的若干改进。 | 9.9.32 |
| 2024-05-14 | 1.15.1 | New Order Single (35=D) 新增算法交易策略支持：<br>- OrdType \<40\> 新增值 'Z' = OZ Algo Order<br>- 新增算法订单参数字段：OZStrategyIdentifier \<27000\>、OZStrategyVersion \<27001\>、NoStrategyParameters \<957\>、StrategyParameterName \<958\>、StrategyParameterType \<959\>、StrategyParameterValue \<960\>、NoRoutingIDs \<215\>、RoutingType \<216\>、RoutingID \<217\><br>- 新增对 Peg Limit 算法订单策略的支持 | 9.9.40 |
| 2024-06-17 | 1.15.1 | 增量刷新行为说明补充：<br>当以 MDUpdateType \<265\> = 1（增量刷新）订阅行情时，oneZero 可能会偶发性发送 Market Data Snapshot Full Refresh (35=W) 以重置价格簿完整状态，之后再继续发送增量刷新消息。此行为此前未在文档中说明。 | 9.5.0 |
| 2024-06-26 | 1.16.0 | 新增产品查询支持：<br>- 添加 Security List Request (35=x)<br>- 添加 Security List (35=y) | 10.2.0 |
| 2024-09-02 | 1.16.0 | 修正 Connectivity > Credentials 中错误引用"Drop Copy Session"的问题（已更正为行情会话和交易会话）。<br>Logon (35=A)：修正 SendingTime \<52\> 字段名。<br>Execution Report (35=8)：补充遗漏字段 Account \<1\>。 | 10.2.0 |
| 2024-09-03 | 1.16.1 | Execution Report (35=8)：修复当 New Order Single (35=D) 指定 OrdType \<40\> = Z 且 OZStrategyIdentifier \<27000\> = "peg_limit" 时，执行回报中 OrdType \<40\> 错误返回 P 而非 Z 的运行时问题。 | 10.0.70, 10.1.40, 10.2.10 |
| 2024-09-20 | 1.16.1 | NewOrderSingle (35=D)：移除 SenderSubID \<50\>（其始终应在消息头中，而非消息体）。<br>Standard Header：新增 SenderSubID \<50\>。 | 无行为变更 |
| 2024-10-28 | 1.16.1 | 补充说明 Market Data Incremental Refresh (35=X) 中当上游流动性提供商出于性能或其他原因限制报价更新时，可能导致部分更新未传达给 FIX Taker 的行为。 | 无行为变更 |
| 2024-12-13 | 1.16.1 | 将特定算法交易策略参数（含 Peg Limit）的说明移至独立文档，请联系支持团队获取。 | 无行为变更 |
| 2025-04-29 | 1.16.1 | Logon (35=A)：修正 HeartBtInt \<108\> 说明，最小值应为 30 秒（而非此前文档所写的 60 秒）。 | 无行为变更 |
| 2025-07-15 | 1.16.1 | MarketData-Snapshot/FullRefresh (W) 及 MarketData-IncrementalRefresh (X)：<br>- 新增 OZQuoteOrigSendingTime \<8898\><br>- 新增 OZQuoteIsImmediatelySent \<8899\> | 10.8.0 |
| 2025-07-21 | 1.16.1 | ExecutionReport (8)：新增 AggressorIndicator \<1057\>。<br>MarketData-Snapshot/FullRefresh (W) 及 MarketData-IncrementalRefresh (X)：在 MDEntryType (269) = Trade (2) 的 NoMDEntries (268) 中新增 AggressorSide \<2446\>。 | 10.9.0 |
| 2025-07-30 | 1.16.1 | 优化以下字段的描述：OZQuoteOrigSendingTime \<8898\>、OZQuoteIsImmediatelySent \<8899\>（适用于 W 和 X 消息）。 | 无行为变更 |
| 2025-08-29 | 1.16.2 | MarketDataSnapshot/FullRefresh (W)、MarketData-IncrementalRefresh (X) 及 ExecutionReport (8)：<br>- 新增 SettlDate \<64\><br>- 新增 MaturityDate \<541\> | 10.8.4, 10.9.0 |
| 2025-11-25 | 1.16.3 | ExecutionReport (8)：<br>- 新增 WorkingIndicator \<636\><br>- 新增 AggressorIndicator \<1057\><br>- OrdStatus \<39\> 新增有效值：0 = New<br>- ExecType \<150\> 新增有效值：I = Order Status、0 = New<br>- 新增监管字段：NoPartyIDs \<453\>、PartyID \<448\>、PartyIDSource \<447\>、PartyRole \<452\>、NoPartySubIDs \<802\>、PartySubID \<523\>、PartySubIDType \<803\>、RegulatoryTradeID \<1903\>、RegulatoryTradeIDSource \<1905\>、RegulatoryTradeIDType \<1906\>。<br><br>MarketData-Snapshot/FullRefresh (W)：补充说明 QuoteID \<299\> 的必填条件。<br><br>交易概述文档扩展，补充说明 WorkingIndicator \<636\> 在执行回报中的作用。 | 10.11.0 |

---

## 简介

本文档概述了通过金融信息交换（FIX）协议与 oneZero Financial Systems 对接的规则与规范。

更多关于 oneZero Financial Systems LLC 及其网关的信息，请访问官方网站：www.onezero.com

FIX 协议的文档和标准请访问 FIX Protocol Limited 官方网站：www.fixprotocol.org

---

## 连接

### 系统架构图

```mermaid
flowchart LR
  OZ[oneZero] --> APIServer[FIX API Server]
  APIServer --> SSL1[SSL]
  SSL1 --> FW1[Firewall]
  FW1 --> NET[Internet / Cross-connect]
  NET --> FW2[Firewall]
  FW2 --> SSL2[SSL]
  SSL2 --> FIXEngine[FIX Engine]
  FIXEngine --> Client[Client]
```

该连接链路表示：客户端侧 FIX Engine 通过 SSL 和防火墙接入公共网络或专线互联，再连接到 oneZero 侧的 FIX API Server。

### 初始连接流程

在连接 oneZero 前，需要申请调整 oneZero 防火墙规则，以允许客户端 IP 接入。

连接 oneZero FIX 4.4 API 的步骤如下：

1. 客户端向 oneZero FIX Server 指定端口发起 TCP 连接。
2. 客户端发送 FIX Logon 消息（35=A）。
3. oneZero 返回 FIX Logon 响应（35=A）。
4. oneZero / 客户端交换心跳消息（35=0）。

### 凭证

客户端连接 oneZero FIX API 时，将从 oneZero 获得以下配置信息，建议在 FIX 引擎中将其设置为可配置项：

| FIX 会话（行情会话与交易会话分别独立配置） |
| --- |
| IP 地址 |
| 端口 |
| SenderCompID |
| TargetCompID |
| 密码（Password） |

### 验证

在正式测试 FIX API 合规性前，所有通过 FIX 连接 oneZero 的客户端应先使用 TELNET 进行网络连通性测试：

```
telnet <IP地址> <端口>
```

出现空白界面表示连接成功。如遇到错误，请联系 oneZero 技术支持。

---

## 使用说明

### FIX 版本

本规范主要基于 FIX 4.4 标准。为满足监管及其他要求并保持标准合规性，部分额外字段取自 FIX 5.0 SP2（包含扩展包直至 FIX 5.0 SP2 EP284）。

除非另有说明，字段编号、名称和数据类型均遵循 FIX Trading Community 的发布标准。

### 非标准字段

oneZero 为满足额外报告需求添加了部分自定义字段和字段值。这些字段或值通常以字符 "OZ" 开头进行标识。

### 消息定义中的"必填"列

消息规范中包含名为"Req"的列，用于标识对应字段是否必须存在：

- **Y** = 必填
- **N** = 非必填
- **C** = 条件必填，Notes 列会详细说明其必填条件

### FIX 字段顺序

字段始终位于指定的消息区段（消息头、消息体或消息尾）中。

除非另有说明，oneZero 发出消息中字段的排列顺序可能与规范中的顺序不同。例外情况：重复组定义中指定的第一个字段，在每个组条目中始终排在第一位。

### 连接保活要求

客户端须在每个已连接的 FIX 会话上，至少每 30 秒向 oneZero 发送一条心跳消息（35=0）。不满足此要求的会话可能因通信中断而被断开。

### UTCTimestamp 格式

UTCTimestamp 可采用毫秒格式（`YYYYMMDD-HH:MM:SS.sss`）或微秒格式（`YYYYMMDD-HH:MM:SS.ssssss`）。

---

## FIX 消息

### 标准消息头

所有 oneZero FIX 消息均包含以下标准消息头。

| 标签 | 名称 | 必填 | 类型 | 说明 |
| --- | --- | --- | --- | --- |
| 8 | BeginString | Y | String | 消息的第一个字段。固定值为 "FIX.4.4"。 |
| 9 | BodyLength | Y | int | 消息的第二个字段。 |
| 35 | MessageType | Y | String | 消息的第三个字段。 |
| 34 | MsgSeqNum | Y | int | 消息序列号，可嵌入消息头之外。 |
| 49 | SenderCompID | Y | String | oneZero 提供给客户端的 SenderCompID。 |
| 52 | SendingTime | Y | UTCTimestamp | 消息发送的 UTC 时间。 |
| 56 | TargetCompID | Y | String | oneZero 提供给客户端的 TargetCompID。 |
| 115 | OnBehalfOfCompID | N | String | 券商/用户协调使用的客户端标识。可用于将特定交易分配给桥接上的不同账户。 |
| 50 | SenderSubID | N | String | 券商/用户协调使用的客户端分组标识。零售系统中应为底层交易分组的唯一标识；个人交易者应设置为与券商协商一致的值。 |

### 登录（Logon）

客户端发送登录消息以启动 FIX 会话。oneZero FIX 实现在初始 Logon 消息中包含 Password 字段用于身份验证。

| 标签 | 名称 | 必填 | 类型 | 说明 |
| --- | --- | --- | --- | --- |
|  | \<标准消息头\> | Y |  | MsgType \<35\> = A |
| 98 | EncryptMethod | Y | int | 消息加密方式。有效值：0 = 不加密 |
| 108 | HeartBtInt | Y | int | 客户端希望 oneZero 定期发送心跳的间隔秒数。该值应不超过 30。 |
| 141 | ResetSeqNumFlag | C | Boolean | 强制双端自动重置序列号。行情会话必须设置为 Y。 |
| 554 | Password | Y | String | 券商提供给客户端的登录密码。 |

### 心跳（Heartbeat）

心跳消息由 oneZero 或客户端发送，用于保持连接活跃及验证 FIX 连接状态。心跳消息也用于响应测试请求（Test Request）。

> **注意**：请参阅上文"连接保活要求"章节，了解 oneZero 对客户端会话心跳的额外要求。

| 标签 | 名称 | 必填 | 类型 | 说明 |
| --- | --- | --- | --- | --- |
|  | \<标准消息头\> | Y |  | MsgType \<35\> = 0 |
| 112 | TestReqID | N | String | 若为响应测试请求，则包含对应 TestRequest 中 TestReqID \<112\> 的值。 |

### 测试请求（Test Request）

测试请求由 oneZero 或客户端发送，用于验证双向 FIX 连通性。接收方需回复心跳消息（Heartbeat）。

| 标签 | 名称 | 必填 | 类型 | 说明 |
| --- | --- | --- | --- | --- |
|  | \<标准消息头\> | Y |  | MsgType \<35\> = 1 |
| 112 | TestReqID | N | String | 该标识符将在对应回复心跳消息的 TestReqID \<112\> 字段中返回。 |

### 重传请求（Resend Request）

重传请求由接收方发起，用于触发消息重新传输。当检测到序列号间隙、消息丢失或会话初始化时使用。

| 标签 | 名称 | 必填 | 类型 | 说明 |
| --- | --- | --- | --- | --- |
|  | \<标准消息头\> | Y |  | MsgType \<35\> = 2 |
| 7 | BeginSeqNo | Y | int | 本次会话中需重传的起始序列号。 |
| 16 | EndSeqNo | Y | int | 本次会话中需重传的终止序列号。设置为 0 表示重传 BeginSeqNo \<7\> 之后的所有消息。 |

### 拒绝（Reject）

当客户端发送的 FIX 消息不被支持、配置有误或格式错误时，oneZero 发送拒绝消息。条件允许时会提供拒绝原因和说明。

| 标签 | 名称 | 必填 | 类型 | 说明 |
| --- | --- | --- | --- | --- |
|  | \<标准消息头\> | Y |  | MsgType \<35\> = 3 |
| 371 | RefTagID | N | int | 导致拒绝的 FIX 字段标签号。 |
| 372 | RefMsgType | N | String | 导致拒绝的消息的 MsgType \<35\>。 |
| 373 | SessionRejectReason | N | int | 拒绝原因枚举值。 |
| 45 | RefSeqNum | Y | int | 导致拒绝的消息的 MsgSeqNum \<34\>。 |
| 58 | Text | N | String | 拒绝原因说明文本。 |

### 登出（Logout）

登出消息由 oneZero 或客户端发送，用于终止 FIX 会话。大多数 FIX 引擎会自动生成登出消息及回复。当适用时，oneZero 会在 Text \<58\> 字段中提供登出原因。

| 标签 | 名称 | 必填 | 类型 | 说明 |
| --- | --- | --- | --- | --- |
|  | \<标准消息头\> | Y |  | MsgType \<35\> = 5 |
| 58 | Text | N | String | 登出原因（如有）。 |

---

## 行情订阅（Quoting）

### 概述

连接到 oneZero FIX API 行情会话后，客户端可通过发送行情数据请求消息（Market Data Request，35=V）订阅 oneZero 的实时流式报价更新。若请求中包含无效交易品种，oneZero FIX 引擎将返回行情数据请求拒绝消息（Market Data Request Reject，35=Y）。建议每个交易品种使用独立的 Market Data Request 消息。

对于有效的 Market Data Request (35=V)，oneZero FIX API 会针对每个品种响应 Market Data Snapshot Full Refresh (35=W) 或 Market Data Incremental Refresh (35=X)，并在 FIX 会话存续期间持续推送报价更新。客户端可通过发送 SubscriptionRequestType \<263\> = 2（取消行情订阅）的 Market Data Request (35=V) 来取消特定品种或品种组的行情推送。

oneZero 支持两种行情推送方式：**全量刷新**和**增量刷新**。首次发送 Market Data Request (35=V) 时通过 MDUpdateType \<265\> 字段指定推送方式，会话内后续请求保持一致。

### 全量刷新

对于 MDUpdateType \<265\> = 0（全量刷新）的有效 Market Data Request (35=V)，oneZero 将针对每个品种响应 Market Data Snapshot Full Refresh (35=W) 并在会话期间持续推送更新。

#### 消息交互流程

1. 客户端发送 Market Data Request (35=V) 消息。
2. oneZero 响应：
   - 若请求无效，返回 Market Data Request Reject (35=Y)
   - 或持续推送 Market Data Snapshot Full Refresh (35=W)（当 \<263\> = 1 时）
3. 客户端可选择发送 \<263\> = 2 的 Market Data Request (35=V) 取消订阅。
4. 客户端登出后所有推送停止。

```mermaid
sequenceDiagram
  participant Client as Client FIX Engine
  participant Gateway as oneZero Gateway

  Client->>Gateway: Market Data Request (35=V) Subscribe
  alt 请求无效
    Gateway-->>Client: Market Data Request Reject (35=Y)
  else 请求有效
    Gateway-->>Client: Market Data Snapshot Full Refresh (35=W)
    Gateway-->>Client: 持续推送 Full Refresh (35=W)
  end
  opt 取消订阅
    Client->>Gateway: Market Data Request (35=V), <263>=2
  end
  Note over Client,Gateway: Client Logout 后停止全部推送
```

### 增量刷新

对于 MDUpdateType \<265\> = 1（增量刷新）的有效 Market Data Request (35=V)，oneZero 将响应 MDUpdateAction \<279\> = 0（New）的 Market Data Incremental Refresh (35=X)。后续价格变化通过 MDUpdateAction \<279\> = 1（Change）的增量刷新推送；若品种被删除，则推送 MDUpdateAction \<279\> = 2（Delete）。

> **注意**：在增量刷新订阅场景下，某些情况下 oneZero 可能偶发性发送 Market Data Snapshot Full Refresh (35=W) 来重置价格簿完整状态，后续再继续推送增量刷新消息。当 Market Data Incremental Refresh (35=X) 跟随在 Full Refresh 之后，且 MDUpdateAction \<279\> = 1 或 2 时，增量消息中的 MDEntryID \<278\> 将对应全量刷新消息中的 QuoteEntryID \<299\>。

> **注意**：部分流动性提供商可能出于性能优化或其他原因限制报价更新输出，这可能导致某些报价更新未传达给 FIX Taker。因此，FIX Taker 可能收到针对未曾收到过的报价的删除（Delete）更新。建议 FIX Taker 在收到 MDEntryID \<278\> 与系统中已知报价不对应的 MDUpdateAction \<279\> = 2（Delete）时，直接忽略该消息。

#### 消息交互流程

1. 客户端为每个目标品种发送 Market Data Request (35=V)，设置 \<263\> = 1（订阅快照+更新）、\<265\> = 1（增量刷新）。
2. 对于每个 Market Data Request，oneZero 响应：
   - 若品种无效，返回 Market Data Request Reject (35=Y)
   - 对有效品种返回 MDUpdateAction \<279\> = 0（New）的 Market Data Incremental Refresh (35=X)
3. 对于已订阅品种，oneZero 推送：
   - MDUpdateAction \<279\> = 1（Change）：价格变动
   - MDUpdateAction \<279\> = 2（Delete）：撤销报价
   - （如需全量更新）Market Data Full Refresh (35=W)
4. 客户端登出后所有推送停止。

```mermaid
sequenceDiagram
  participant Client as Client FIX Engine
  participant Gateway as oneZero Gateway

  Client->>Gateway: Market Data Request (35=V), <263>=1, <265>=1
  alt 品种无效
    Gateway-->>Client: Market Data Request Reject (35=Y)
  else 品种有效
    Gateway-->>Client: Market Data Incremental Refresh (35=X), <279>=0 New
    Gateway-->>Client: Market Data Incremental Refresh (35=X), <279>=1 Change
    Gateway-->>Client: Market Data Incremental Refresh (35=X), <279>=2 Delete
    opt 需要重置全量簿
      Gateway-->>Client: Market Data Snapshot Full Refresh (35=W)
    end
  end
  Note over Client,Gateway: Client Logout 后停止全部推送
```

### 行情数据请求（Market Data Request）

| 标签 | 名称 | 必填 | 类型 | 说明 |
| --- | --- | --- | --- | --- |
|  | \<标准消息头\> | Y |  | MsgType \<35\> = V |
| 262 | MDReqID | Y | String | 本次行情数据请求的唯一（会话内）标识符。建议在此字段中包含时间戳以保证唯一性。 |
| 263 | SubscriptionRequestType | Y | char | 请求类型枚举值：<br>- 1 = 订阅（快照+持续更新）<br>- 2 = 取消之前的订阅 |
| 264 | MarketDepth | Y | int | 请求的市场深度（价格档位数量）。 |
| 265 | MDUpdateType | Y | int | 请求的更新类型：<br>- 0 = 全量刷新<br>- 1 = 增量刷新 |
| 267 | NoMDEntryTypes | Y | int | 请求的 MDEntryType \<269\> 数量。有效值：必须为 2。 |
| >269 | MDEntryType | Y | char | 请求的报价方向：<br>- 0 = 买价（Bid）<br>- 1 = 卖价（Offer） |
| 146 | NoRelatedSym | Y | int | 请求的品种数量。 |
| >55 | Symbol | Y | String | 请求报价的交易品种代码。 |

### 行情数据请求拒绝（Market Data Request Reject）

| 标签 | 名称 | 必填 | 类型 | 说明 |
| --- | --- | --- | --- | --- |
|  | \<标准消息头\> | Y |  | MsgType \<35\> = Y |
| 262 | MDReqID | Y | String | 被拒绝的 Market Data Request (35=V) 的 MDReqID。 |
| 281 | MDReqRejReason | N | char | 拒绝行情数据请求的原因枚举值。 |
| 58 | Text | N | String | 拒绝的补充说明（如有）。 |

### 行情快照全量刷新（Market Data Snapshot Full Refresh）

| 标签 | 名称 | 必填 | 类型 | 说明 |
| --- | --- | --- | --- | --- |
|  | \<标准消息头\> | Y |  | MsgType \<35\> = W |
| 262 | MDReqID | Y | String | 必须包含发起请求的 Market Data Request 消息的 MDReqID \<262\>。 |
| 55 | Symbol | Y | String | 本次更新的交易品种代码。 |
| 268 | NoMDEntries | Y | NumInGroup | 后续 MDEntry 条目的数量。 |
| >269 | MDEntryType | Y | char | 报价类型：<br>- 0 = 买价（Bid）<br>- 1 = 卖价（Offer）<br>- 2 = 成交价（Trade）：表示该品种最近成交的价格，通常来自交易所。 |
| >270 | MDEntryPx | Y | Price | 行情条目的价格。 |
| >271 | MDEntrySize | N | Qty | 行情条目的数量。 |
| >276 | QuoteCondition | N | MultipleValueString | 报价条件描述：<br>- A = 可交易报价<br>- I = 指示性报价 |
| >282 | MDEntryOriginator | N | String | 行情条目的来源方。 |
| >299 | QuoteEntryID | C | String | 行情条目的唯一标识符。<br><br>当 MDEntryType \<269\> 为 0 或 1 时必填。<br><br>在同一会话中，同一品种的不同报价的 QuoteEntryID 在会话期间保持唯一。仅当消息描述全新报价时才会发送新 ID；若消息是取消已有报价或仅更新其部分属性（如price变化但volume不变），则沿用相同的 QuoteEntryID，以便接收方识别被更新的报价。 |
| >8898 | OZQuoteOrigSendingTime | N | UTCTimestamp | 报价由 LP 发送的时间。<br><br>对于源自 oneZero 定价引擎外部的报价，包含提供方在来源端的发送时间。<br><br>注：若值等同于 1970年1月1日，表示提供方未提供来源端发送时间。 |
| >8899 | OZQuoteIsImmediatelySent | N | Boolean | 对于源自 oneZero 定价引擎外部的报价，指示数据是否无人工延迟发布。<br><br>有效值：<br>- Y = 报价正在尽快发布，无人工延迟<br>- N = 报价经过延迟后发布或重新发布<br><br>注：人工延迟来源示例包括：价格簿深度可见性限制、报价频率限制、定价算法约束及其他配置驱动行为。 |
| >2446 | AggressorSide | N | char | 导致撮合事件的主动报价方或委托方方向：<br>- 1 = 买入 / 卖价方（Ask side）<br>- 2 = 卖出 / 买价方（Bid side）<br><br>仅当 MDEntryType (269) = Trade (2) 且成交方主动方信息可用时提供。 |
| >64 | SettlDate | N | LocalMktDate | 报价的结算日期（如有）。 |
| >541 | MaturityDate | N | LocalMktDate | 报价的到期/定盘日期（如有）。 |

### 行情增量刷新（Market Data Incremental Refresh）

| 标签 | 名称 | 必填 | 类型 | 说明 |
| --- | --- | --- | --- | --- |
|  | \<标准消息头\> | Y |  | MsgType \<35\> = X |
| 262 | MDReqID | Y | String | 必须包含发起请求的 Market Data Request 消息的 MDReqID \<262\>。 |
| 268 | NoMDEntries | Y | int | 后续 MDEntry 条目的数量。有效值：必须大于零。 |
| >279 | MDUpdateAction | Y | char | 行情条目的变更类型：<br>- 0 = 新增（New）<br>- 1 = 变更（Change）<br>- 2 = 删除（Delete） |
| >269 | MDEntryType | Y | char | 行情条目类型：<br>- 0 = 买价（Bid）<br>- 1 = 卖价（Offer）<br>- 2 = 成交价（Trade） |
| >55 | Symbol | Y | String | 本次更新的交易品种代码。 |
| >278 | MDEntryID | C | String | 本行情条目的唯一标识符。当 MDEntryType \<269\> 为 0 或 1 时必填。 |
| >270 | MDEntryPx | N | Price | 本行情条目的价格。 |
| >271 | MDEntrySize | N | Qty | 行情条目的数量。 |
| >276 | QuoteCondition | N | MultipleValueString | 报价条件描述：<br>- A = 可交易报价<br>- I = 指示性报价 |
| >282 | MDEntryOriginator | N | String | 报价来源方。 |
| >8898 | OZQuoteOrigSendingTime | N | UTCTimestamp | 报价由 LP 发送的时间（同全量刷新说明）。 |
| >8899 | OZQuoteIsImmediatelySent | N | Boolean | 指示报价是否无人工延迟发布（同全量刷新说明）。 |
| >2446 | AggressorSide | N | char | 导致撮合事件的主动方方向（同全量刷新说明）。 |
| >64 | SettlDate | N | LocalMktDate | 报价的结算日期（如有）。 |
| >541 | MaturityDate | N | LocalMktDate | 报价的到期/定盘日期（如有）。 |

### 报价取消（Quote Cancel）

| 标签 | 名称 | 必填 | 类型 | 说明 |
| --- | --- | --- | --- | --- |
|  | \<标准消息头\> | Y |  | MsgType \<35\> = Z |
| 117 | QuoteID | Y | String | 本取消消息所引用报价的唯一 ID。 |
| 298 | QuoteCancelType | Y | int | 有效值：<br>- 4 = 取消全部报价<br>- 1 = 取消指定品种报价 |
| 295 | NoQuoteEntries | C | NumInGroup | 当 QuoteCancelType \<298\> = 1（取消指定品种）时必填。 |
| >55 | Symbol | C | String | 要取消的品种代码。当 NoQuoteEntries \<295\> > 0 时必填。 |

---

## 交易（Trading）

### 概述

连接到 oneZero FIX API 交易会话后，客户端可通过发送新建单消息（New Order Single，35=D）发起交易请求。oneZero FIX API 将立即响应 ExecType \<150\> = A（PendingNew）的执行回报（Execution Report，35=8）。

由于信用额度不足或其他故障导致订单未能进入工作状态时，将收到 ExecType \<150\> = 8（Rejected）的执行回报。

若已配置，当订单被 oneZero FIX API 接受时，将发送 ExecType \<150\> = 0（New）、WorkingIndicator \<636\> = N 的执行回报；当订单在系统中进入积极撮合阶段时，将发送第二条 ExecType \<150\> = I（Order Status）、WorkingIndicator \<636\> = Y 的执行回报。ExecType 从 0（New）转换为 8（Rejected）的情况是合法的。

若进行中的订单部分成交，每次部分成交将单独发送 OrdStatus \<39\> = 1（Partially Filled）的执行回报；完全成交后发送 ExecType \<150\> = 2（Fill）的执行回报。

若订单超时或被用户取消，将发送 ExecType \<150\> = 4（Canceled）的执行回报；该报告中的 CumQty \<14\> 字段将反映已撤销订单的任何部分成交数量。

若客户端希望取消正在处理中的交易，可发送撤单请求（Order Cancel Request，35=F）。若订单无法撤单，将返回撤单拒绝消息（Order Cancel Reject，35=9）；若成功撤单，订单完成后 oneZero FIX API 将返回 ExecType \<150\> = 4（Canceled）的执行回报，其中包含已成交数量。

```mermaid
sequenceDiagram
  participant Client as Client FIX Engine
  participant Gateway as oneZero Gateway

  Client->>Gateway: New Order Single (35=D)
  Gateway-->>Client: Execution Report (35=8), ExecType=A PendingNew

  alt 订单被拒绝
    Gateway-->>Client: Execution Report (35=8), ExecType=8 Rejected
  else 订单被接受
    Gateway-->>Client: Execution Report (35=8), ExecType=0 New, WorkingIndicator=N
    opt 进入积极撮合
      Gateway-->>Client: Execution Report (35=8), ExecType=I Order Status, WorkingIndicator=Y
    end
    opt 部分成交
      Gateway-->>Client: Execution Report (35=8), OrdStatus=1 Partially Filled, ExecType=F
      Gateway-->>Client: Execution Report (35=8), OrdStatus=1 Partially Filled, ExecType=F
    end
    alt 完全成交
      Gateway-->>Client: Execution Report (35=8), OrdStatus=2 Filled, ExecType=F
    else 超时或被取消
      Gateway-->>Client: Execution Report (35=8), OrdStatus=4 Canceled, ExecType=4
    end
  end
```

```mermaid
sequenceDiagram
  participant Client as Client FIX Engine
  participant Gateway as oneZero Gateway

  Client->>Gateway: Order Cancel Request (35=F)
  alt 无法撤单
    Gateway-->>Client: Order Cancel Reject (35=9)
  else 撤单成功
    Gateway-->>Client: Execution Report (35=8), ExecType=4 Canceled
  end
```

### 订单类型与有效期行为矩阵

|  | IOC（立即成交或撤销） | GTC（持续有效） | FOK（全部成交或撤销） |
| --- | --- | --- | --- |
| **市价单（Market）** | 仅发起一次撮合，以最优价格完成请求数量。 | 尝试成交直至桥接市场超时，以最优价格完成请求数量。 | 仅发起一次撮合；必须匹配能满足或超过所需数量的报价（不扫描价格簿）。 |
| **限价单（Limit）** | 仅发起一次撮合；必须匹配价格等于或优于指定价格的报价。 | 尝试成交直至超时；必须匹配价格等于或优于指定价格的报价。 | 仅发起一次撮合；必须同时满足：数量 >= 所需数量 且价格等于或优于指定价格（不扫描价格簿）。 |
| **基于报价的订单（Previously Quoted）** | 仅发起一次撮合；必须指定之前收到的特定报价（QuoteID），若报价未知或已失效则撤单。 | 不支持。 | 仅发起一次撮合；数量必须满足或超过所需数量，且必须指定之前收到的特定报价（不扫描价格簿）。 |
| **OZ 算法订单（OZ Algo Order）** | 是否适用取决于具体算法策略，详见附录 1。 | 是否适用取决于具体算法策略，详见附录 1。 | 是否适用取决于具体算法策略，详见附录 1。 |

### 新建单（New Order Single）

| 标签 | 名称 | 必填 | 类型 | 说明 |
| --- | --- | --- | --- | --- |
|  | \<标准消息头\> | Y |  | MsgType \<35\> = D |
| 1 | Account | C | String | 客户端定义的账户名称。<br><br>在指定的风险管理交易会话下发单时必填。<br><br>零售系统中应为底层交易者的唯一标识；个人交易者可设置为任意值或省略。 |
| 11 | ClOrdID | Y | String | 客户端提供的交易标识符，必须在所有历史交易会话中全局唯一。 |
| 21 | HandlInst | N | char | 允许值：<br>- 1 = 自动执行，私有，无券商干预 |
| 55 | Symbol | Y | String | 交易品种代码。 |
| 54 | Side | Y | char | 委托方向：<br>- 1 = 买入<br>- 2 = 卖出 |
| 38 | OrderQty | Y | Qty | 委托数量（外汇订单中为货币对第一货币数量）。 |
| 40 | OrdType | Y | char | 订单类型：<br>- 1 = 市价单<br>- 2 = 限价单<br>- D = 基于报价的订单<br>- Z = OZ 算法订单 |
| 44 | Price | C | Price | 订单价格。当 OrdType \<40\> = 2（限价单，设置限价）或 = D（必须匹配 QuoteID \<117\> 指定报价的价格）时必填。 |
| 58 | Text | N | String | 客户端可选的备注字段。 |
| 59 | TimeInForce | Y | char | 订单有效期枚举值：<br>- 1 = 持续有效（GTC）<br>- 3 = 立即成交或撤销（IOC）<br>- 4 = 全部成交或撤销（FOK）<br><br>当 OrdType \<40\> = D（基于报价的订单）时不支持 GTC (1)。 |
| 60 | TransactTime | Y | UTCTimestamp | 订单创建时间（UTC 格式）。 |
| 117 | QuoteID | C | String | 正在交易的具体报价的唯一 ID。仅对 Previously Quoted (40=D) 订单必填，其他订单类型忽略。 |
| 8887 | OZTakerRequestedSpread | N | Qty | 专有字段，详情请联系 oneZero 支持。默认禁用，含非零值的消息将被拒绝直至启用。 |
| 8888 | OZTakerOrderType | N | int | 专有字段，详情请联系 oneZero 支持。 |
| 33010 | OZTakerPortfolioID | C | int | 券商投资组合 ID。在指定的风险管理交易会话下发单时必填。 |
| 215 | NoRoutingIDs | C | NumInGroup | RoutingID 条目数量。某些订单类型必填，详见附录 1：算法交易策略。 |
| >216 | RoutingType | C | int | 指定 RoutingID \<217\> 的类型。有效值：1 = 目标机构（Target Firm）。当 NoRoutingIDs \<215\> > 0 时必填。 |
| >217 | RoutingID | C | String | 标识订单应路由到的目标。有效值：若 RoutingType = Target Firm，必须为产品中配置的有效做市商 ID。当 NoRoutingIDs \<215\> > 0 时必填。 |
| 27000 | OZStrategyIdentifier | C | String | 当 OrdType \<40\> = Z 时使用的算法策略名称。当 OrdType \<40\> = Z 时必填，详见附录 1。 |
| 27001 | OZStrategyVersion | C | int | OZStrategyIdentifier 中算法策略的版本号。当 OrdType \<40\> = Z 时必填，详见附录 1。 |
| 957 | NoStrategyParameters | C | NumInGroup | 策略参数数量。当 OrdType \<40\> = Z 时必填，详见附录 1。 |
| >958 | StrategyParameterName | C | String | 参数名称。当 NoStrategyParameters \<957\> > 0 时必填。 |
| >959 | StrategyParameterType | C | int | 参数数据类型。当 NoStrategyParameters \<957\> > 0 时必填。 |
| >960 | StrategyParameterValue | C | String | 参数值。当 NoStrategyParameters \<957\> > 0 时必填。 |

### 执行回报（Execution Report）

| 标签 | 名称 | 必填 | 类型 | 说明 |
| --- | --- | --- | --- | --- |
|  | \<标准消息头\> | Y |  | MsgType \<35\> = 8 |
| 1 | Account | N | String | 客户端定义的账户名称。 |
| 11 | ClOrdID | Y | String | 对应订单消息中客户端发送的 ClOrdID \<11\> 唯一标识符。 |
| 37 | OrderID | Y | String | 做市方 FIX 引擎为原始订单分配的唯一订单 ID。 |
| 17 | ExecID | Y | String | 做市方 FIX 引擎为本次执行回报分配的唯一 ID。ExecID 仅保证在单一会话存续期间唯一；会话重连后 ID 可能重复，且不保证在多个同时连接的会话间唯一。 |
| 39 | OrdStatus | Y | char | 对应订单的当前状态：<br>- A = 待新建（已接收）<br>- 0 = 新建（已被 oneZero 交易系统接受）<br>- 1 = 部分成交（有成交但未完全成交）<br>- 2 = 完全成交<br>- 4 = 已取消（可有部分成交但未完全成交）<br>- 8 = 已拒绝（无成交） |
| 150 | ExecType | Y | char | 本次回报的类型枚举值：<br>- A = 待新建（已接收）<br>- I = 订单状态（仅为信息性状态更新，无新成交）<br>- 0 = 新建（已被 oneZero 交易系统接受）<br>- 4 = 已取消<br>- 8 = 已拒绝（无成交）<br>- F = 成交（完整成交或部分成交通知） |
| 55 | Symbol | Y | String | 原始订单请求中的交易品种代码。 |
| 54 | Side | Y | char | 原始请求的买卖方向：<br>- 1 = 买入<br>- 2 = 卖出 |
| 38 | OrderQty | Y | Qty | 原始委托数量（仅供参考，不代表成交数量）。 |
| 40 | OrdType | Y | char | 原始订单的 OrdType \<40\>：<br>- 1 = 市价单 / 2 = 限价单 / D = 基于报价 / Z = OZ 算法订单 |
| 44 | Price | N | Price | 原始订单请求价格。 |
| 59 | TimeInForce | Y | char | 原始请求的有效期枚举值（GTC / IOC / FOK）。 |
| 31 | LastPx | N | Price | 当 ExecType \<150\> = F（成交）时，设置为本次成交的价格。 |
| 32 | LastQty | N | Qty | 当 ExecType \<150\> = F（成交）时，设置为本次成交的数量。 |
| 151 | LeavesQty | Y | Qty | 原始委托数量中的剩余未成交数量。 |
| 14 | CumQty | Y | Qty | 对应订单目前的累计已成交数量。 |
| 6 | AvgPx | Y | Price | 对应订单所有成交的平均价格。当 ExecType \<150\> = A（待新建）时为 0。 |
| 64 | SettlDate | N | LocalMktDate | 当 ExecType \<150\> = F（成交）时，设置为本次成交的 UTC 结算日期。 |
| 541 | MaturityDate | N | LocalMktDate | 本次成交的到期/定盘日期（如有）。 |
| 75 | TradeDate | N | LocalMktDate | 当 ExecType \<150\> = F（成交）时，设置为本次成交的 UTC 交易日期。 |
| 103 | OrdRejReason | N | int | 若 ExecType \<150\> = 8（已拒绝），则为拒绝原因。 |
| 58 | Text | N | String | 若 ExecType \<150\> 为 8（已拒绝）或 4（已取消），且有说明信息可提供，则包含说明文本。 |
| 60 | TransactTime | N | UTCTimestamp | 原始订单创建时间（UTC），当 ExecType \<150\> = A（待新建）时不发送。 |
| 382 | NoContraBrokers | N | NumInGroup | 后续 ContraBroker 重复组实例数量（如存在必须 > 0）。 |
| >375 | ContraBroker | C | String | 底层交易对手方名称。当 NoContraBrokers \<382\> > 0 时必填，且必须是重复组的第一个字段。 |
| >437 | ContraTradeQty | N | Qty | 归属于 ContraBroker \<375\> 的成交数量。 |
| >655 | ContraLegRefID | N | String | 归属于 ContraBroker \<375\> 的交易 ID。 |
| >8890 | OZContraTradePrice | N | Price | 归属于 ContraBroker \<375\> 的成交价格。 |
| 8891 | OZLastContraBroker | N | String | 本次成交的底层交易对手方名称。 |
| 8892 | OZLastContraTradePrice | N | Price | 本次成交的底层交易对手方价格。 |
| 8893 | OZLastContraLegRefID | N | Price | 本次成交回报中底层交易对手方的交易 ID。 |
| 1057 | AggressorIndicator | N | Boolean | Y = 订单发起方为主动方；N = 订单发起方为被动方 |
| 636 | WorkingIndicator | N | Boolean | Y = 订单正在被积极撮合；N = 订单已被接受但尚未进入工作状态 |
| 453 | NoPartyIDs | N | NumInGroup | 参与方 ID 数量。 |
| >448 | PartyID | C | String | 参与方标识符或代码（如任意字符串、LEI、MIC Code、"XOFF" 等）。 |
| >447 | PartyIDSource | C | String | 标识 PartyID 值的类型/来源：<br>- D = 自定义代码<br>- G = MIC<br>- N = LEI |
| >452 | PartyRole | C | String | 标识 PartyID \<448\> 的角色类型：<br>- 63 = 系统内化机构（SI）<br>- 64 = 多边交易设施（MTF）<br>- 126 = 对手客户账户 |
| >802 | NoPartySubIDs | N | NumInGroup | 参与方子 ID 数量。 |
| >523 | PartySubID | C | String | 参与方子标识符或代码。 |
| >803 | PartySubIDType | C | int | PartySubID \<523\> 的类型。当 NoPartySubIDs \<802\> > 0 时必填。有效值：84 = LEI |
| 1907 | NoRegulatoryTradeIDs | N | NumInGroup | 监管交易 ID 数量。 |
| >1903 | RegulatoryTradeID | C | String | 政府监管机构或监管组织要求用于监管报告的交易标识符。当 NoRegulatoryTradeIDs \<1907\> > 0 时必填。 |
| >1905 | RegulatoryTradeIDSource | C | String | 标识在 RegulatoryTradeID \<1903\> 中产生该值的报告实体。当 RegulatoryTradeID \<1903\> 存在时必填。有效值：<br>- 1 = UTI（若为 USI，将为创建 USI 的实体命名空间，符合 USI 数据标准） |
| >1906 | RegulatoryTradeIDType | C | int | 指定 RegulatoryTradeID \<1903\> 中提供的交易 ID 类型。当 RegulatoryTradeID \<1903\> 存在时必填。有效值：0 = 当前（UTI） |

### 撤单请求（Order Cancel Request）

| 标签 | 名称 | 必填 | 类型 | 说明 |
| --- | --- | --- | --- | --- |
|  | \<标准消息头\> | Y |  | MsgType \<35\> = F |
| 41 | OrigClOrdID | Y | String | 客户端希望撤销的订单的 ClOrdID \<11\> 值。 |
| 11 | ClOrdID | Y | String | 客户端指定的用于标识本次撤单请求的唯一 ID。 |
| 54 | Side | Y | char | 客户端希望撤销的订单请求中的 Side \<55\> 值：<br>- 1 = 买入<br>- 2 = 卖出 |
| 60 | TransactTime | Y | UTCTimestamp | 本次撤单请求由交易者或交易系统发起/释放的时间。 |

### 撤单拒绝（Order Cancel Reject）

| 标签 | 名称 | 必填 | 类型 | 说明 |
| --- | --- | --- | --- | --- |
|  | \<标准消息头\> | Y |  | MsgType \<35\> = 9 |
| 37 | OrderID | Y | String | FIX 引擎为原始已接受订单分配的唯一订单 ID。若 CxlRejReason \<102\> = 1（未知订单），则为通用标识符（如 'NONE'）。 |
| 41 | OrigClOrdID | Y | String | 被拒绝的 Order Cancel Request \<35=F\> 中 OrigClOrdID \<41\> 的值。 |
| 11 | ClOrdID | Y | String | 被拒绝的 Order Cancel Request \<35=F\> 中 ClOrdID \<11\> 的值。 |
| 39 | OrdStatus | Y | char | 指示未能被撤销的订单当前状态的枚举值。有效值参见 Execution Report \<35=8\> 中 OrdStatus \<39\> 的有效值。 |
| 102 | CxlRejReason | Y | char | 指示撤单被拒绝原因的枚举值：<br>- 0 = 撤单时机已过<br>- 1 = 未知订单<br>- 3 = 订单已处于待撤单或待修改状态<br>- 99 = 其他 |
| 434 | CxlRejResponseTo | Y | char | 指示本拒绝消息针对的请求类型：<br>- 1 = 撤单请求 |
| 60 | TransactTime | Y | UTCTimestamp | 该订单最后一次操作的执行时间。 |

---

## 产品查询（Product Inquiries）

### 证券列表请求（Security List Request）

| 标签 | 名称 | 必填 | 类型 | 说明 |
| --- | --- | --- | --- | --- |
|  | \<标准消息头\> | Y |  | MsgType \<35\> = x |
| **320** | SecurityReqID | Y | String | 客户端提供的本请求唯一标识符（会话内唯一）。将在对应的 Security List (35=y) 消息中回传。 |
| **559** | SecurityListRequestType | Y | int | 请求类型：<br>- 4 = 所有证券 |

### 证券列表（Security List）

| 标签 | 名称 | 必填 | 类型 | 说明 |
| --- | --- | --- | --- | --- |
|  | \<标准消息头\> | Y |  | MsgType \<35\> = y |
| **146** | NoRelatedSym | N | NumInGroup | 后续重复品种实例数量。如存在必须 > 0。 |
| **>55** | Symbol | C | String | 产品的交易品种代码。当 NoRelatedSym \<146\> > 0 时必填，且必须是重复组的第一个字段。 |
| **320** | SecurityReqID | Y | String | 回传来自对应 Security List Request (35=x) 消息中 SecurityReqID \<320\> 的值。 |
| **322** | SecurityResponseID | Y | String | 本响应的唯一标识符（会话内唯一）。 |
| **560** | SecurityRequestResult | Y | int | 对应请求（由 SecurityReqID \<320\> 标识）的结果：<br>- 0 = 有效请求 |

---

## 公司行动（Corporate Actions）

### 证券状态（Security Status）

| 标签 | 名称 | 必填 | 类型 | 说明 |
| --- | --- | --- | --- | --- |
|  | \<标准消息头\> | Y |  | MsgType \<35\> = f |
| **55** | Symbol | Y | String | 发生公司行动的交易品种。 |
| **292** | CorporateAction | Y | MultipleValueString | 公司行动类型：<br>- A = 股息（Dividend）<br>- J = 拆股（Split） |
| **15** | Currency | C | Currency | 股息货币。当 CorporateAction \<292\> = A 时必填。 |
| **332** | HighPx | C | Price | 多头股息（Long dividend）。当 CorporateAction \<292\> = A 时必填。 |
| **333** | LowPx | C | Price | 空头股息（Short dividend）。当 CorporateAction \<292\> = A 时必填。 |
| **31** | LastPx | C | Price | 拆股后的品种价格。当 CorporateAction \<292\> = J 时必填。 |
| **330** | BuyVolume | C | Qty | 拆股后的新股份数量。当 CorporateAction \<292\> = J 时必填。 |
| **331** | SellVolume | C | Qty | 拆股前的原股份数量。当 CorporateAction \<292\> = J 时必填。 |
| **10001** | Liquidate Fractional Shares | C | Boolean | 指示拆股中零碎股份的处理方式：<br>- 0 = 四舍五入（如 1.4 → 1.0，1.5 → 2.0）<br>- 1 = 清算（如 1.6 → 1.0，0.6 以客户执行方向的价格簿最优价格现金偿付）<br><br>当 CorporateAction \<292\> = J 时必填。 |
| **58** | Text | N | String | 关于公司行动的备注说明。 |

---

## 账户查询（Account Inquiries）

### 持仓查询说明

通过使用持仓请求消息（Request For Positions）及相关的持仓请求确认（Request For Positions Ack）和持仓报告（Position Report）消息，可查询一个或多个保证金账户的逐品种聚合持仓。交互流程如下：

1. 客户端发送持仓请求消息（Request For Positions），指定一个或多个要查询的保证金账户。
2. 客户端将**始终**收到持仓请求确认（Request For Positions Ack）消息，该消息指示请求是否成功以及后续将发送的持仓报告数量。请注意，持仓报告数量可能为零，例如请求失败或查询的保证金账户中无非零持仓。
3. 客户端收到**零条或多条**持仓报告消息（如持仓请求确认中所示）。每条报告包含特定保证金账户中单一品种的聚合持仓信息；持仓为 0 的品种不会生成报告。例如，若初始请求中指定了三个保证金账户，其中第一个账户有 2 个非零持仓，第二个有 7 个，第三个无非零持仓，则将收到 9 条独立的持仓报告。

```mermaid
sequenceDiagram
  participant Client as Client FIX Engine
  participant Gateway as oneZero Gateway

  Client->>Gateway: Request For Positions (35=AN)
  Gateway-->>Client: Request For Positions Ack (35=AO)
  alt 有非零持仓
    Gateway-->>Client: Position Report (35=AP)
    Gateway-->>Client: Position Report (35=AP)
    Gateway-->>Client: Position Report (35=AP)
  else 无持仓或请求失败
    Note over Client,Gateway: 不发送 Position Report 或发送 0 条
  end
```

### 持仓请求（Request For Positions）

| 标签 | 名称 | 必填 | 类型 | 说明 |
| --- | --- | --- | --- | --- |
|  | \<标准消息头\> | Y |  | MsgType \<35\> = AN |
| **60** | TransactTime | Y | UTCTimestamp | 请求发起时间（UTC 格式）。 |
| **710** | PosReqID | Y | String | 本请求的唯一标识符，由发送方选择。 |
| **724** | PosReqType | Y | int | 请求报告类型。固定值：0 = 持仓 |
| **453** | NoPartyIDs | Y | NumInGroup | 有效值：必须 >= 1 |
| **>448** | PartyID | Y | String | 必须为请求查询持仓的账户的保证金账户 ID。<br><br>也可指定特殊值 "\*"（不含引号），表示请求当前连接有权访问的所有保证金账户的持仓。 |

### 持仓请求确认（Request For Positions Ack）

| 标签 | 名称 | 必填 | 类型 | 说明 |
| --- | --- | --- | --- | --- |
|  | \<标准消息头\> | Y |  | MsgType \<35\> = AO |
| **710** | PosReqID | Y | String | 包含关联持仓请求消息中 PosReqID \<710\> 字段的值。 |
| **721** | PosMaintRptID | Y | String | 本消息的唯一标识符，由发送方选择。 |
| **727** | TotalNumPosReports | Y | int | 本消息之后将发送的持仓报告总数。有效值：必须 >= 0。 |
| **728** | PosReqResult | Y | int | 请求结果：<br>- 0 = 有效请求<br>- 1 = 无效或不支持的请求<br>- 2 = 未找到符合条件的持仓 |
| **729** | PosReqStatus | Y | char | 请求状态：<br>- 0 = 已完成<br>- 2 = 已拒绝 |
| **58** | Text | N | String | 如有，包含关于本报告内容的附加说明（如 PosReqResult \<728\> = 1 时可说明原因）。 |

### 持仓报告（Position Report）

| 标签 | 名称 | 必填 | 类型 | 说明 |
| --- | --- | --- | --- | --- |
|  | \<标准消息头\> | Y |  | MsgType \<35\> = AP |
| **710** | PosReqID | Y | String | 包含关联 35=AN 消息中 PosReqID \<710\> 字段的值。 |
| **715** | ClearingBusinessDate | Y | LocalMktDate | 始终设置为报告生成时的 UTC 日期。 |
| **721** | PosMaintRptID | Y | String | 本消息的唯一标识符，由发送方选择。 |
| **728** | PosReqResult | Y | char | 请求结果。固定值：0 = 有效请求 |
| **453** | NoPartyIDs | Y | NumInGroup | 提供的 PartyID (448) 数量。有效值：固定为 1。 |
| **>448** | PartyID | Y | String | 将设置为本报告中持仓所对应账户的保证金账户 ID。 |
| **55** | Symbol | Y | String | 本报告中持仓的交易品种代码。请参阅下文"持仓报告中的品种说明"了解此字段的重要信息。 |
| **702** | NoPositions | Y | NumInGroup | 在字段 703 和 704 中指定的持仓数量。固定为 1。 |
| **>703** | PosType | Y | String | 持仓类型。有效值：TOT = 总交易数量 |
| **>704** | LongQty | Y | Qty | 该品种净多头（买入）持仓规模。始终 >= 0。 |
| **>705** | ShortQty | Y | Qty | 该品种净空头（卖出）持仓规模。始终 >= 0。 |
| **>8883** | OZUsedMargin | N | Qty | 本持仓当前占用的保证金金额，以账户入金货币计价。如不可用（如定价缺失导致无法转换为账户货币），则不提供此字段。 |
| **>8885** | OZUnrealizedProfitOrLoss | N | Qty | 本持仓当前未实现盈亏（正为盈利，负为亏损），以账户入金货币计价。如不可用，则不提供此字段。 |
| **8880** | OZAccountCurrency | Y | Currency | 保证金账户的入金货币。 |

#### 持仓报告中的品种说明

持仓报告消息中的 Symbol \<55\> 将显示公共根 Taker 品种代码（若多个价格数据源对应同一品种）。例如，假设产品配置为在同一保证金账户可访问的两个不同数据源上报价 EUR/USD，一个以 "|EURUSD.inst" 报价，另一个以 "|EURUSD.mkt" 报价。查询账户持仓时，生成的持仓报告将包含在 "|EURUSD.inst" 和 "|EURUSD.mkt" 上执行的所有持仓，且 Symbol 字段将设置为根品种 "|EURUSD"。

---

### 保证金查询说明

通过"保证金查询"（Collateral Inquiry）消息及相关的"保证金查询确认"（Collateral Inquiry Ack）和"保证金报告"（Collateral Report）消息，可查询一个或多个保证金账户的抵押品和保证金利用率信息。可检索的信息包括：逐币种账户子余额、账户入金货币、以入金货币计的账户总余额，以及当前账户保证金利用率百分比。

交互流程如下：

1. 客户端发送保证金查询消息（Collateral Inquiry，35=BB），指定一个或多个要查询的保证金账户。
2. 客户端将**始终**收到保证金查询确认（Collateral Inquiry Ack，35=BG），指示请求是否成功以及后续将发送的保证金报告（Collateral Report，35=BA）数量。请注意，报告数量可能为零，例如请求失败或查询账户中无任何余额。
3. 客户端收到**零条或多条**保证金报告（Collateral Report，35=BA）。每条报告包含：（A）特定保证金账户中特定货币的子余额信息；（B）保证金账户本身的信息（保证金利用率、入金货币、以入金货币计的账户总余额、当前已用/可用保证金金额（以入金货币计）以及账户当前未实现盈亏（以入金货币计））。每条保证金报告的（A）部分唯一，但（B）部分对于共享同一 CollInquiryID \<909\> 和 PartyID\<448\>（保证金账户）的所有保证金报告相同。任何货币均无子余额的账户不会生成报告。

   示例：若初始请求中指定了三个保证金账户，其中第一个账户有 USD 和 EUR 余额，第二个有 CNY 余额，第三个无余额，则将收到 3 条独立的保证金报告，且三条报告均包含相同的标签值：CollInquiryID \<909\>、OZAccountCurrency \<8880\>、OZAccountBalance \<8881\>、OZMarginUtilizationPercentage\<8882\>、OZUsedMargin \<8883\>、OZFreeMargin \<8884\>、OZUnrealizedProfitOrLoss\<8885\> 和 OZEquity\<8886\>。

```mermaid
sequenceDiagram
  participant Client as Client FIX Engine
  participant Gateway as oneZero Gateway

  Client->>Gateway: Collateral Inquiry (35=BB)
  Gateway-->>Client: Collateral Inquiry Ack (35=BG)
  alt 有子余额/保证金数据
    Gateway-->>Client: Collateral Report (35=BA)
    Gateway-->>Client: Collateral Report (35=BA)
    Gateway-->>Client: Collateral Report (35=BA)
  else 无数据或请求失败
    Note over Client,Gateway: 不发送 Collateral Report 或发送 0 条
  end
```

### 保证金查询（Collateral Inquiry）

| 标签 | 名称 | 必填 | 类型 | 说明 |
| --- | --- | --- | --- | --- |
|  | \<标准消息头\> | Y |  | MsgType \<35\> = BB |
| **909** | CollInquiryId | Y | String | 本请求的唯一标识符，由发送方选择。 |
| **453** | NoPartyIDs | Y | NumInGroup | 提供的 PartyID (448) 数量。必须 >= 1。 |
| **>448** | PartyID | Y | String | 必须为请求查询信息的账户的保证金账户 ID。<br><br>也可指定特殊值 "\*"（不含引号），表示请求当前连接有权访问的所有保证金账户的信息。 |

### 保证金查询确认（Collateral Inquiry Ack）

| 标签 | 名称 | 必填 | 类型 | 说明 |
| --- | --- | --- | --- | --- |
|  | \<标准消息头\> | Y |  | MsgType \<35\> = BG |
| **909** | CollInquiryId | Y | String | 包含关联 35=BB 消息中 CollInquiryId \<909\> 字段的值。 |
| **911** | TotNumReports | Y | int | 本消息之后将发送的保证金报告总数（>= 0）。 |
| **946** | CollInquiryResult | Y | int | 请求结果：<br>- 0 = 成功<br>- 99 = 其他 |
| **945** | CollInquiryStatus | Y | int | 请求状态：<br>- 2 = 已完成<br>- 4 = 已拒绝 |
| **58** | Text | N | String | 如有，包含关于本报告内容的附加说明（如 CollInquiryResult \<946\> = 99 时可说明原因）。 |

### 保证金报告（Collateral Report）

| 标签 | 名称 | 必填 | 类型 | 说明 |
| --- | --- | --- | --- | --- |
|  | \<标准消息头\> | Y |  | MsgType \<35\> = BA |
| **909** | CollInquiryId | Y | String | 包含关联保证金查询（35=BB）消息中 CollInquiryId \<909\> 字段的值。 |
| **908** | CollRptID | Y | String | 本消息的唯一标识符，由发送方选择。 |
| **453** | NoPartyIDs | Y | NumInGroup | 提供的 PartyID (448) 数量。固定为 1。 |
| **>448** | PartyID | Y | String | 将设置为本报告中信息所对应账户的保证金账户 ID。 |
| **15** | Currency | Y | Currency | 在 Quantity \<53\> 中指定的账户子余额所对应的货币。 |
| **53** | Quantity | Y | Qty | 本账户子余额数量，以 Currency \<15\> 指定的货币计价。 |
| **8880** | OZAccountCurrency | Y | Currency | 保证金账户的入金货币。 |
| **8881** | OZAccountBalance | Y | Qty | 账户总余额，以 OZAccountCurrency \<8880\> 指定的入金货币计价。表示账户所有子余额换算为 OZAccountCurrency \<8880\> 后的总和。 |
| **8882** | OZMarginUtilizationPercentage | Y | Percentage | 当前账户保证金利用率，以小数表示（如 0.5 代表 50% 利用率）。 |
| **8883** | OZUsedMargin | Y | Qty | 当前已占用保证金金额，以 OZAccountCurrency \<8880\> 计价。 |
| **8884** | OZFreeMargin | Y | Qty | 仍可用的保证金余额，以 OZAccountCurrency \<8880\> 计价。 |
| **8885** | OZUnrealizedProfitOrLoss | Y | Qty | 账户当前未实现盈亏（正为盈利，负为亏损），以 OZAccountCurrency \<8880\> 计价。 |
| **8886** | OZEquity | Y | Qty | 账户当前净值，以 OZAccountCurrency \<8880\> 计价。 |
| **8889** | OZAccountCredit | Y | Qty | 账户获得的信用额度，以 OZAccountCurrency \<8880\> 计价。 |

---

## 附录 1：算法交易策略

在新建单（New Order Single，35=D）中，OrdType \<40\> = Z（OZ 算法订单）的存在表示一个通过算法交易策略执行订单的请求。

算法交易策略是复杂的执行机制，通常对特定做市商对手方是专有的。即使某一特定策略被多个做市商支持，每个做市商的执行方式或所需参数也可能不同。

所需策略必须通过 OZStrategyIdentifier \<27000\> 设置，所使用策略的版本（这可能影响必填和/或可用参数）必须通过 OZStrategyVersion \<27001\> 指定。

遵循 FIXatdl® 标准中传输策略参数的推荐惯例，使用 FIX 5.0SP2 EP284 StrategyParametersGrp 组件来传达策略参数的名称、数据类型和值（参见字段 NoStrategyParameters \<957\>、StrategyParameterName \<958\>、StrategyParameterType \<959\> 和 StrategyParameterValue \<960\>）。

有关特定策略及其参数可用性的详细信息，请联系您的流动性提供商。如需获取启用算法交易策略以及通过新建单（New Order Single，35=D）执行这些策略的帮助，请联系 oneZero 技术支持。

---

*本文档为 oneZero FIX 4.4 Taker API (ESP) 原始英文规范的中文翻译整理版，技术字段名称、标签编号及枚举值均保留原文表述。如有任何歧义，请以英文原始文档为准。*
