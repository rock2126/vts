# oneZero (OZ) 协助清单 — FIX 4.4 一致性测试

> 适用于 oneZero FIX 4.4 Conformance Test Plan v1.2 (2015-01-12)
> 本文件列出 51 个一致性用例中**必须由 oneZero 端配合**才能完成的测试，以及配合方式。

## 名词约定

| 术语 | 含义 |
|-----|------|
| **客户端 (Client)** | 我方 `onezero-conformance` 测试程序 |
| **OZ / 桥 / 网关** | oneZero Conformance Bridge / FIX Server / Gateway |
| **完全自动 (auto/verify)** | 客户端可独立完成，无需 OZ 介入 |
| **需 OZ 协助 (assisted/manual)** | 客户端无法单方面触发或验证，必须由 OZ 配合 |

---

## 一、需要 OZ 主动操作的用例（共 8 个）

这些用例的**触发动作在 OZ 侧**，客户端只能等待并被动验证。

### Part 1 — Connectivity & Authentication

| ID | 测试内容 | OZ 需要做的动作 |
|----|---------|----------------|
| **1.f** | oneZero 主动发送 Logout (35=5)，Client ACK | OZ 在桥侧主动断开会话发起 Logout |
| **1.g** | Client 用错误密码 (554) Logon → OZ 返回 Reject (35=3) | OZ 确认桥已启用密码校验，并保留独立测试窗口 |
| **1.i** | Optional: ResendRequest (35=2) | OZ 协助制造 SeqNum 缺口（修改任一侧 SeqNum）触发 35=2 |

**为什么客户端做不了**：
- Logout / Reject / ResendRequest 的发起方是服务端
- 错误密码会被主流程会话占用阻塞，需要专门起一次独立 Logon

### Part 3 — Quote Streaming

| ID | 测试内容 | OZ 需要做的动作 |
|----|---------|----------------|
| **3.d** | OZ 推送 35=Z QuoteCancel，Client ACK 而不发 Reject | OZ 在桥侧主动针对某个已订阅 symbol 推 35=Z |
| **3.f** | Optional: MarketDepth(264)>1 → 多档报价 | OZ 调整账户/产品配置以支持多档（当前 SDK 默认 264=1） |

### Part 5 — Order Execution

| ID | 测试内容 | OZ 需要做的动作 |
|----|---------|----------------|
| **5.d** | 跨 session ClOrdID(11) 唯一性校验 | OZ 启用跨 session ClOrdID 唯一性，并配合断开-重连-重发流程 |
| **5.h** | Optional: OnBehalfOfCompID(115) OBO 路由 | OZ 提前为 FixTaker 配置子账户与 OBO 路由表 |

### Part 7 — Corporate Actions

| ID | 测试内容 | OZ 需要做的动作 |
|----|---------|----------------|
| **7.a** | 被动接收 35=f CFD Dividend / Split | OZ 在桥上 Setup 一笔 CFD Dividend，**取消勾选** "Schedule for Later"，立即推送 |

---

## 二、需要 OZ 配置前置条件（共 5 个）

这些用例**客户端能自动跑**，但前置依赖必须 OZ 提前配置好，否则无返回报告。

| ID | 测试内容 | OZ 需要做的前置配置 |
|----|---------|------------------|
| **5.e** | Cancel with Remainder (部分成交后撤单) | 配置稳定能产生 Partial Fill 的账户/挡位流动性 |
| **8.a-pos** | RequestForPositions (35=AN) → 35=AO + 35=AP | 建立一个 **Margin Account** 并填入 `inquiry.margin_account` |
| **8.b-pos** | 同上的核验 | 同上 |
| **8.a-coll** | CollateralInquiry (35=BB) → 35=BG + 35=BA | 同 Margin Account；OZ 需开启 Collateral Reports 1.7.0+ |
| **8.b-coll** | 同上的核验 | 同上 |

> 配置完毕后，这 5 个用例由客户端自动执行并校验。

---

## 三、完全自动的用例（共 38 个）

无需 OZ 介入，运行 `make conformance` 即可批量产出 fixlog 与 `report.md`。

| Part | 自动用例数 | 编号 |
|------|----------|------|
| 1 | 6 | 1.a / 1.b / 1.c / 1.d / 1.e / 1.h |
| 2 | 6 | 2.a / 2.b / 2.c / 2.d / 2.e / 2.f |
| 3 | 4 | 3.a / 3.b / 3.c / 3.e |
| 4 | 5 | 4.a / 4.b / 4.c / 4.d / 4.e |
| 5 | 4 | 5.a / 5.b / 5.c / 5.f / 5.g（5.f/5.g 算 auto） |
| 6 | 5 | 6.a / 6.b / 6.c / 6.d / 6.e |
| 7 | 1 | 7.b |
| 9 | 6 | 9.a-pos / 9.b-pos / 9.c-pos / 9.a-coll / 9.b-coll / 9.c-coll |

---

## 四、给 OZ 的工单 Checklist

执行测试前，请向 oneZero 提交如下需求：

### A. 账户/路由配置（一次性）

- [ ] 创建 1 个 **Margin Account**，并把账号告知客户端（写入 `inquiry.margin_account`）
- [ ] 该 Margin Account 上预置至少 1 笔 Position（用于 8.a-pos / 9.a-pos / 9.b-pos / 9.c-pos）
- [ ] 启用 Collateral Reports（OZ Adapter ≥ 1.7.0）
- [ ] 该账户配置一个能稳定 Partial Fill 的 Symbol/挡位（用于 5.e / 6.d）
- [ ] 为 FixTaker 配置 1 个 OBO ID（115），客户端用它发 35=D（用于 5.h，可选）
- [ ] 启用 MarketDepth>1 的产品/账户（用于 3.f，可选）
- [ ] 启用密码校验，确认错误密码会回 35=3 Reject（用于 1.g）

### B. 联调时点协助操作

约定一个测试窗口，OZ 配合**逐项触发**：

- [ ] 1.f — 桥侧主动发起 Logout
- [ ] 1.g — 客户端用错密码 Logon，OZ 观察并配合 Reject
- [ ] 1.i — OZ 调整 SeqNum 制造缺口，观察 ResendRequest
- [ ] 3.d — 桥侧针对已订阅 symbol 推 35=Z
- [ ] 5.d — 客户端断开重连后用相同 ClOrdID 重发，OZ 观察拒绝
- [ ] 7.a — 桥上 Setup CFD Dividend，立即推送（不延后调度）

### C. 核验输出

OZ 协助完成后，客户端汇总：

```bash
cd decode/onezero-conformance
make conformance              # 自动跑可自动的部分
# 完成 OZ 协助操作后再次执行
make conformance-report       # 重新汇总 report.md
```

---

## 五、状态码说明

每个用例的 `Mode` 决定执行策略，`Status` 反映结果：

| Mode | 含义 |
|------|------|
| `auto` | 客户端完全自动执行 |
| `verify` | 离线扫描 fixlog 验证字段约束 |
| `assisted` | 需 OZ 在桥侧配合操作 |
| `manual` | 客户端无法触发，仅打印操作指引 |

| Status | 含义 |
|--------|------|
| `PASS` | 通过 |
| `FAIL` | 不通过（关键失败） |
| `SKIP` | 前置条件未满足（如未配 Margin Account） |
| `MANUAL` | 等待 OZ 协助操作 |
| `VERIFY` | 自动判定不充分，需人工核验 fixlog |

---

## 六、参考

- 官方文档：[oneZero-FIX-4.4-一致性测试计划.md](./oneZero-FIX-4.4-%E4%B8%80%E8%87%B4%E6%80%A7%E6%B5%8B%E8%AF%95%E8%AE%A1%E5%88%92.md)
- 实现入口：[main.go](./main.go)
- 用例文件：[part1_logon.go](./part1_logon.go) · [part2_3_quote.go](./part2_3_quote.go) · [part4_5_6_order.go](./part4_5_6_order.go) · [part7_8_9_inquiry.go](./part7_8_9_inquiry.go)
