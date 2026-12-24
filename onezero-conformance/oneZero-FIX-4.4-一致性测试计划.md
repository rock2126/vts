# FIX 4.4 一致性测试计划（Conformance Test Plan）

**机密与专有（Confidential and Proprietary）**

本文档所含的所有信息均为 oneZero Financial Systems LLC 的专有信息，仅可在已签署 NDA 协议的前提下，分发、共享或以其他方式提供给 oneZero Financial Systems 的客户与合作伙伴。

**版本：1.2 — 2015/01/12**

Copyright © 2013 - 2018 — oneZero Financial Systems, LLC
Confidential and Proprietary

---

## 目录

- [版本历史](#版本历史)
- [简介](#简介)
  - [目的](#目的)
  - [功能](#功能)
  - [系统概览](#系统概览)
  - [参考资料](#参考资料)
- [连接与认证（Connectivity and Authentication）](#连接与认证connectivity-and-authentication)
  - [Part 1：测试用例](#part-1测试用例)
  - [Part 2：FIX 消息验证](#part-2fix-消息验证)
- [行情订阅（Quote Streaming）](#行情订阅quote-streaming)
  - [Part 3：测试用例](#part-3测试用例)
  - [Part 4：FIX 消息验证](#part-4fix-消息验证)
- [订单执行（Order Execution）](#订单执行order-execution)
  - [Part 5：测试用例](#part-5测试用例)
  - [Part 6：FIX 消息验证](#part-6fix-消息验证)
- [公司行动（Corporate Actions，OneZero Adapter 1.6.4）](#公司行动corporate-actionsonezero-adapter-164)
  - [Part 7：测试用例](#part-7测试用例)
- [持仓查询（Query Positions，OneZero Adapter 1.7.0）](#持仓查询query-positionsonezero-adapter-170)
  - [Part 8：测试用例（持仓查询）](#part-8测试用例持仓查询)
  - [Part 9：FIX 消息验证（持仓查询）](#part-9fix-消息验证持仓查询)
- [保证金报告（Collateral Reports，OneZero Adapter 1.7.0）](#保证金报告collateral-reportsonezero-adapter-170)
  - [Part 8：测试用例（保证金报告）](#part-8测试用例保证金报告)
  - [Part 9：FIX 消息验证（保证金报告）](#part-9fix-消息验证保证金报告)

---

## 版本历史

| 版本号 | 日期       | 变更说明                                                       |
| ------ | ---------- | -------------------------------------------------------------- |
| 1.0    | 2012/12/12 | 初始版本                                                       |
| 1.1    | 2014/06/21 | 更新测试计划结构，在适当位置添加 FIX 标签号以辅助测试参与者    |
| 1.2    | 2016/03/31 | 新增"持仓查询"与"保证金报告"测试章节                           |

---

## 简介

### 目的

本文档旨在阐述通过金融信息交换协议（FIX，Financial Information eXchange）与 oneZero Financial Systems Gateway 对接所需遵循的交互规则，并定义验证这些规则所需的测试用例。

### 功能

oneZero FIX 4.4 API 专为现货市场设计，特别是外汇（FX）与差价合约（CFDs）。该 FIX API 接入 oneZero 的报价 / 交易路由引擎，主要支持以下功能：

- 连接与认证（Connectivity and Authentication）
- 行情订阅（Quote Streaming，含订阅与增量更新）
- 订单执行（Order Execution）

### 系统概览

```
┌──────────────┐ ┌───┐ ┌───┐                   ┌───┐ ┌───────────┐ ┌──────────┐
│ Client FIX   │ │ S │ │ 防 │   Internet /     │ 防 │ │ oneZero   │ │ oneZero  │
│ Engine       │ │ S │ │ 火 │   Cross-connect  │ 火 │ │ FIX       │ │ Gateway  │
│  客户端 FIX   │ │ L │ │ 墙 │ ················│ 墙 │ │ Server    │ │ 网关     │
└──────────────┘ └───┘ └───┘                   └───┘ └───────────┘ └──────────┘
```

数据流：客户端 FIX 引擎 → SSL → 防火墙 → 互联网 / 专线 → 防火墙 → SSL → oneZero FIX Server → oneZero Gateway

### 参考资料

- 关于 oneZero Financial Systems, LLC 与 oneZero Financial Systems Gateway 的更多信息：[www.onezero.com](http://www.onezero.com)
- FIX 协议的文档与标准（由 FIX Protocol Limited 发布）：[www.fixprotocol.org](http://www.fixprotocol.org)

---

## 连接与认证（Connectivity and Authentication）

### Part 1：测试用例

请执行以下测试用例，部分用例需要 oneZero 的协助。

| 测试用例 | 报价（Quoting） | 交易（Trading） |
| -------- | --------------- | --------------- |
| **1.a)** 客户端在预定义端口上向 oneZero FIX Server 建立 Socket 连接 | Pass / Fail | Pass / Fail |
| **1.b)** 客户端发送登录消息 Logon（35=A） | Pass / Fail | Pass / Fail |
| **1.c)** oneZero 返回登录响应 Logon Response（35=A） | Pass / Fail | Pass / Fail |
| **1.d)** oneZero 与客户端互发心跳消息 Heartbeat（35=0） | Pass / Fail | Pass / Fail |
| **1.e)** 客户端发送 Logout（35=5），oneZero 确认 Logout（35=5） | Pass / Fail | Pass / Fail |
| **1.f)** oneZero 发送 Logout（35=5），客户端确认 Logout（35=5） | Pass / Fail | Pass / Fail |
| **1.g)** 客户端发送 Logon（35=A）时携带错误的 Password（554），oneZero 返回 Reject（35=5） | Pass / Fail | Pass / Fail |
| **1.h)** oneZero 与客户端在 Trade / Quote 会话上重置序列号（Sequence Number） | Pass / Fail | Pass / Fail |
| **1.i)** 可选：oneZero 与客户端测试 Resend Request（35=2） 功能，双方各自修改序列号以触发重发请求 | Pass / Fail | Pass / Fail |

### Part 2：FIX 消息验证

使用 Part 1 场景生成的日志，按照以下标准验证 FIX 消息。

| FIX 消息验证项 | 报价（Quoting） | 交易（Trading） |
| -------------- | --------------- | --------------- |
| **2.a)** BeginString（8）始终存在，且为消息的第一个字段 | Pass / Fail | Pass / Fail |
| **2.b)** BodyLength（9）始终存在，且为消息的第二个字段 | Pass / Fail | Pass / Fail |
| **2.c)** MessageType（35）始终存在，且为消息的第三个字段 | Pass / Fail | Pass / Fail |
| **2.d)** 验证 MsgSeqNum（34）、SenderCompID（49）、TargetCompID（56）始终存在 | Pass / Fail | Pass / Fail |
| **2.e)** 验证 Password（554）仅出现在 Logon（35=A） 消息中，不会出现在其它消息类型中 | Pass / Fail | Pass / Fail |
| **2.f)** 验证 ResetSeqNumFlag（141）按照 **1.h** 中约定的行为正确设置；同时验证 Quoting 会话每次登录均执行重置 | Pass / Fail | Pass / Fail |

---

## 行情订阅（Quote Streaming）

### Part 3：测试用例

请执行以下测试用例，部分用例需要 oneZero 的协助。

| 测试用例 | 结果 |
| -------- | ---- |
| **3.a)** 客户端发送 MarketDataRequest（35=V），oneZero 响应 MarketDataSnapshot / Full Refresh（35=W），双方核对报价 | Pass / Fail |
| **3.b)** 客户端针对多个产品发送 MarketDataRequest（35=V），记录是采用批量（Bulk）还是按品种逐条（Individual）的方式，并核对报价 | Bulk / Individual |
| **3.c)** 客户端发送一笔包含不支持品种（如 XXX/YYY）的 MarketDataRequest（35=V），oneZero 返回 MarketDataRequestReject（35=Y）。客户端应确认拒绝消息，且在该会话有效期内不应再次尝试订阅该不支持的品种 | Pass / Fail |
| **3.d)** oneZero 针对客户端正在接收报价的品种向其发送 QuoteCancel（35=Z）。客户端应确认收到该 QuoteCancel，不得向 oneZero Bridge 回送拒绝消息 | Pass / Fail |
| **3.e)** 可选：客户端发送 MarketDataRequest（35=V），其中 SubscriptionRequestType（263）= "Unsubscribe"（2）以取消订阅；双方验证报价已停止 | Pass / Fail |
| **3.f)** 可选：客户端发送 MarketDataRequest（35=V），其中 MarketDepth（264）> 1，oneZero 向客户端发送多档价格带；双方验证价格带的数量与深度 | Pass / Fail |

### Part 4：FIX 消息验证

使用 Part 3 场景生成的日志，按照以下标准验证 FIX 消息。

| FIX 消息验证项 | 结果 |
| -------------- | ---- |
| **4.a)** MarketDataRequest（35=V）中的 MDReqID（262）始终存在，且在同一会话内唯一 | Pass / Fail |
| **4.b)** MarketDataRequest（35=V）中的 MDUpdateType（265）始终存在，且取值固定为 0（Full Refresh） | Pass / Fail |
| **4.c)** MarketDataRequest（35=V）中的 NoMDEntryTypes（267）始终存在，且取值固定为 2 | Pass / Fail |
| **4.d)** 若 **3.b** 采用批量（Bulk）订阅，则 MarketDataRequest（35=V）中 NoRelatedSym（146）= 请求的品种数量；否则 NoRelatedSym（146）= 1 | Pass / Fail |
| **4.e)** MarketDataRequestReject（35=Y）中 MDReqID（262）必须与被拒绝的 MarketDataRequest（35=V） 中的 MDReqID（262）一致 | Pass / Fail |

---

## 订单执行（Order Execution）

### Part 5：测试用例

请执行以下测试用例，部分用例需要 oneZero 的协助。

| 测试用例 | 结果 |
| -------- | ---- |
| **5.a)** 客户端发送 NewOrderSingle（35=D），oneZero 返回 ExecutionReport（35=8），其中 OrdStatus（39）= "Pending New"（A），ExecType（150）= "Pending New"（A） | Pass / Fail |
| **5.b)** 客户端发送 NewOrderSingle（35=D），oneZero 返回 ExecutionReport（35=8），其中 ExecType（150）= "Trade"（F），OrdStatus（39）= "Filled"（2）；双方核对成交要素 | Pass / Fail |
| **5.c)** 重复 **5.b**，覆盖客户端所支持的每一种 TimeInForce（GTC / IOC / FOK）以及订单类型（Limit、Market、PrevQuoted）。下单时变更 Symbol（55）、Side（54）、OrderQty（38） | Pass / Fail |
| **5.d)** 客户端断开连接后重新连接并下新订单；oneZero 验证 NewOrderSingle（35=D）中的 ClOrdID（11）跨会话唯一 | Pass / Fail |
| **5.e)** **带剩余量取消（Cancel with Remainder）**：客户端发送 NewOrderSingle（35=D），oneZero 返回 ExecutionReport（35=8），其中 ExecType（150）= "Canceled"（4），CumQty（14）为已成交量；双方核对成交要素 | Pass / Fail |
| **5.f)** **拒单（Rejects）**：客户端发送 NewOrderSingle（35=D），oneZero 返回 ExecutionReport（35=8），其中 ExecType（150）= "Rejected"（8）；双方核对 OrdRejectReason（103） | Pass / Fail |
| **5.g)** **订单取消（Order Cancel）**：客户端发送 NewOrderSingle（35=D），oneZero 将订单保持在 "New" 状态；客户端发送 OrderCancelRequest（35=F），oneZero 返回 ExecutionReport（35=8），其中 ExecType = "Canceled"（4） | Pass / Fail |
| **5.h)** **代理 CompID 下单（On Behalf Of CompID，可选）**：oneZero 为 FixTaker 配置一个 OBO ID；客户端发送 NewOrderSingle（35=D） 时将 Tag 115 设置为 oneZero 配置的 OBO ID | Pass / Fail |

### Part 6：FIX 消息验证

使用 Part 5 场景生成的日志，按照以下标准验证 FIX 消息。

| FIX 消息验证项 | 结果 |
| -------------- | ---- |
| **6.a)** NewOrderSingle（35=D）中的 ClOrdID（11）始终存在，且跨会话唯一 | Pass / Fail |
| **6.b)** 对 **5.b** 与 **5.c** 中每笔交易，验证 NewOrderSingle（35=D）中的 Symbol（55）、Side（54）、OrderQty（38）、TimeInForce（59）、OrdType（40）；若 OrdType（40）= "Limit"（2），则同时验证 Price（44） | Pass / Fail |
| **6.c)** 对 **5.b** 与 **5.c** 中每笔交易，在 ExecutionReport（35=8，原文为 35=D，疑似笔误）且 ExecType = "Trade"（F）、OrdStatus（39）= "Filled"（2） 的消息中，验证 Symbol（55）、Side（54）、OrderQty（38）、TimeInForce（59）、OrdType（40）、LastPx（31）、CumQty（14） | Pass / Fail |
| **6.d)** 针对 **5.e**，验证客户端使用 CumQty（14） 作为最终成交量 | Pass / Fail |
| **6.e)** 针对 **5.g**，验证 OrderCancelRequest（35=F）中 OrigClOrdID（41）与待取消的 NewOrderSingle（35=D） 中的 ClOrdID（11）一致 | Pass / Fail |

---

## 公司行动（Corporate Actions，OneZero Adapter 1.6.4）

### Part 7：测试用例

请执行以下测试用例，本节用例均需要 oneZero 的协助。

| 测试用例 | 结果 |
| -------- | ---- |
| **7.a)** 设置一笔 CFD 分红（CFD Dividend）并立即发送，请勿勾选 "Schedule for Later"（计划稍后发送） | Pass / Fail |
| **7.b)** 客户端验证已收到 CFD Dividend（35=f）：核对 short value（333）、long value（332）、currency（15）、Corporate Action 应为 "A"（292）以及 symbol（55） | Pass / Fail |

---

## 持仓查询（Query Positions，OneZero Adapter 1.7.0）

### Part 8：测试用例（持仓查询）

请执行以下测试用例，部分用例需要 oneZero 的协助。

| 测试用例 | 结果 |
| -------- | ---- |
| **8.a)** 客户端发送 RequestForPositions（35=AN），oneZero 响应 RequestForPositionsAck（35=AO）以及若干 PositionReport（35=AP）。执行此用例需先配置一个保证金账户（Margin Account） | Pass / Fail |
| **8.b)** 客户端验证已正确收到 RequestForPositionsAck（35=AO） 以及对应数量的 PositionReport（35=AP） | Pass / Fail |

### Part 9：FIX 消息验证（持仓查询）

使用 Part 5（即 Part 8）场景生成的日志，按照以下标准验证 FIX 消息。

| FIX 消息验证项 | 结果 |
| -------------- | ---- |
| **9.a)** 验证 RequestForPositions（35=AN） 中 Tag 710（PosReqID） 与所有响应消息（RequestForPositionsAck（35=AO） 及 PositionReport（35=AP））中的 Tag 710 一致 | Pass / Fail |
| **9.b)** 验证 RequestForPositionsAck（35=AO） 中 Tag 727（TotalNumPosReports） 等于客户端实际收到的 PositionReport（35=AP） 数量 | Pass / Fail |
| **9.c)** 验证客户端处理的 PositionReport（35=AP） 中 Tag 728（PosReqResult）、Tag 448（PartyID）、Tag 55（Symbol） 与一致性测试桥（Conformance Bridge）上的保证金持仓信息一致 | Pass / Fail |

---

## 保证金报告（Collateral Reports，OneZero Adapter 1.7.0）

### Part 8：测试用例（保证金报告）

请执行以下测试用例，部分用例需要 oneZero 的协助。

| 测试用例 | 结果 |
| -------- | ---- |
| **8.a)** 客户端发送 CollateralInquiry（35=BB），oneZero 响应 CollateralInquiryACK（35=BG） 以及若干 CollateralReport（35=BA） | Pass / Fail |
| **8.b)** 客户端验证已正确收到 CollateralInquiryACK（35=BG） 以及对应数量的 CollateralReport（35=BA） | Pass / Fail |

### Part 9：FIX 消息验证（保证金报告）

使用 Part 5（即 Part 8）场景生成的日志，按照以下标准验证 FIX 消息。

| FIX 消息验证项 | 结果 |
| -------------- | ---- |
| **9.a)** 验证 CollateralInquiry（35=BB） 中 Tag 909（CollInquiryID） 与所有响应消息（CollateralInquiryACK（35=BG） 及 CollateralReport（35=BA））中的 Tag 909 一致 | Pass / Fail |
| **9.b)** 验证 CollateralInquiryACK（35=BG） 中 Tag 911（TotNumReports） 等于客户端实际收到的 CollateralReport（35=BA） 数量 | Pass / Fail |
| **9.c)** 验证所有 CollateralReport（35=BA） 中：Tag 15（Currency）、Tag 53（Quantity）、Tag 448（PartyID）、Tag 8880（OZAccountCurrency）、Tag 8881（OZAccountBalance）、Tag 8882（OZMarginUtilizationPercentage） 与一致性测试桥（Conformance Bridge）上的保证金信息一致 | Pass / Fail |

---

*Copyright © 2013 - 2018 — oneZero Financial Systems, LLC — Confidential and Proprietary*
