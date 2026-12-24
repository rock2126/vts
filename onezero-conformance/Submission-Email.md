# OZ Conformance Submission Email — Draft

- Status: DRAFT (not yet sent)
- Last updated: 2026-05-22
- Attachment: `Decode-OZ-Conformance-20260522.zip` (15.6 KB)

---

## English version

**Subject:** Decode — oneZero FIX 4.4 Taker Conformance UAT Submission (2026-05-22) — 31 PASS / 0 FAIL

**To:** *(oneZero Conformance / Integration team)*
**Cc:** *(Decode FIX Connectivity team)*

Hi oneZero Conformance team,

Please find attached our oneZero FIX 4.4 Taker Conformance UAT submission package for **Decode**.

### Test environment

| Item | Value |
|------|-------|
| Endpoint | `taker-conformance-uat.onezero.com` (`147.160.254.6`) |
| Quote session | port `10319` — `Decode_UAT_Q` ⇄ `Onezero_UAT_Q`, `141=Y` |
| Trade session | port `10320` — `Decode_UAT_T` ⇄ `Onezero_UAT_T`, `141` omitted |
| Source IP | `13.215.120.134/32` (whitelisted with oneZero) |
| Transport | TLS 1.2+, SNI `taker-conformance-uat.onezero.com` |
| FIX engine | Decode in-house (`decode/utils/onezero`) |
| Run timestamp | **2026-05-22 04:28:21 UTC** |

### Results

| Status | Count |
|--------|------:|
| **PASS** | **31** |
| VERIFY | 1 (1.e — needs fixlog-tail confirmation) |
| MANUAL | 7 (require oneZero operator action) |
| SKIP | 12 (Parts 7–9, pending Inquiry-session provisioning) |
| **FAIL** | **0** |
| **Total** | **51** |

All 51 cases are accounted for. No failures. Full per-case evidence is in
`Conformance-Report.md` and `report-all.md`; raw FIX message captures are in
`quote-122821.fixlog` and `trade-122821.fixlog` (SOH bytes rendered as `|`
for readability).

### Disclosed caveats (please review)

1. **`trade` fixlog contains a few orders with non-normalised limit prices**
   (e.g. `44=0.5617749999999999`). This is a test-harness float64 artifact
   when synthesising "away-from-market" limit prices and is correctly
   rejected by oneZero with `"Allowed decimal places: 5"`. Our production
   gateway rounds to instrument precision via the symbol-precision table
   before sending — this is harness-only behaviour.

2. **Case 5.e (Cancel-with-Remainder) PASSes via the Cancel-Reject-after-Fill
   path** (`35=9` `OrdRejReason=1 "Too Late"`), because UAT IOC orders did
   not partially fill within the test window. The protocol semantics are
   correct, but if you require an explicit `partial-fill → cancel-remainder`
   sample, please advise and we will re-run with a forced partial-fill
   scenario (e.g. counter-liquidity injection on your side).

3. **Parts 7–9 (Corporate Actions / Positions / Collateral) are SKIP**
   pending oneZero-side provisioning of the Inquiry session
   (`port` + `SenderCompID` + `TargetCompID`). Our config has the slot
   wired (`inquiry_session.enabled: false` in `conformance.redacted.yaml`)
   — we can flip it on and re-run once you provide the credentials.

### Items requiring oneZero coordination

- **1.f** — server-initiated Logout (`35=5`)
- **1.g** — Logon with wrong password → expect `35=3` Reject
- **1.i** — ResendRequest (`35=2`) by modifying SeqNum on either side
- **3.d** — Bulk subscribe across many symbols (manual joint verification)
- **3.f** — Snapshot vs. Incremental refresh boundary
- **5.d** — Cross-session ClOrdID uniqueness check (please coordinate)
- **5.h** — Optional OBO routing (`OnBehalfOfCompID 115`)

We are available to run any of the above jointly at your convenience.

### Package contents

```
Decode-OZ-Conformance-20260522.zip
├── Conformance-Report.md          ← formal report, v1.2 FINAL
├── report-all.md                  ← per-case machine-generated summary
├── conformance.redacted.yaml      ← runtime config (password tag 554 redacted)
├── quote-122821.fixlog            ← Quote session capture
└── trade-122821.fixlog            ← Trade session capture
```

`Password` (tag `554`) is redacted throughout. It is transmitted only on
Logon (`35=A`) and held nowhere else.

Please let us know:
1. Whether the above 3 caveats are acceptable for sign-off, or any re-runs
   you would like us to perform.
2. Inquiry-session credentials so we can complete Parts 7–9.
3. A proposed time window for jointly executing the 7 `MANUAL` cases.

Thank you for your support.

Best regards,
Decode Trading Platform Engineering
*FIX Connectivity team*

---

## 中文版

**主题：** Decode — oneZero FIX 4.4 Taker Conformance UAT 提交（2026-05-22）— 31 PASS / 0 FAIL

**收件人：** *(oneZero Conformance / Integration team)*
**抄送：** *(Decode FIX Connectivity team)*

oneZero Conformance 团队 你好，

随邮件附上 Decode 对 oneZero FIX 4.4 Taker Conformance UAT 的提交包。

### 测试环境

| 项 | 值 |
|----|----|
| 端点 | `taker-conformance-uat.onezero.com` (`147.160.254.6`) |
| Quote 会话 | port `10319` — `Decode_UAT_Q` ⇄ `Onezero_UAT_Q`，`141=Y` |
| Trade 会话 | port `10320` — `Decode_UAT_T` ⇄ `Onezero_UAT_T`，省略 `141` |
| 源 IP | `13.215.120.134/32`（已在 oneZero 白名单） |
| 传输 | TLS 1.2+，SNI `taker-conformance-uat.onezero.com` |
| FIX 引擎 | Decode 自研（`decode/utils/onezero`） |
| 运行时间 | **2026-05-22 04:28:21 UTC** |

### 结果

| 状态 | 数量 |
|------|----:|
| **PASS** | **31** |
| VERIFY | 1（1.e — 需对 fixlog 末尾确认） |
| MANUAL | 7（需 oneZero 侧操作） |
| SKIP | 12（Parts 7–9，待 Inquiry 会话开通） |
| **FAIL** | **0** |
| **合计** | **51** |

51 个用例全部覆盖、无失败。逐用例证据见 `Conformance-Report.md` 与
`report-all.md`；原始 FIX 报文见 `quote-122821.fixlog` 与 `trade-122821.fixlog`
（SOH 字节渲染为 `|` 便于阅读）。

### 主动披露的 3 个注意点（请审阅）

1. **`trade` fixlog 中若干订单的 limit price 未做精度归一化**
   （如 `44=0.5617749999999999`）。这是测试 harness 构造"远离市价"
   limit 时 float64 运算的产物；oneZero 已正确以
   `"Allowed decimal places: 5"` Reject。**生产环境的交易网关走 SymbolPrecision
   表做强制 round，不会出现此情况** —— 仅 harness 行为。

2. **用例 5.e（Cancel with Remainder）通过的是 Cancel-Reject-after-Fill 支路**
   （`35=9`，`OrdRejReason=1 "Too Late"`），因为 UAT 环境的 IOC 订单在测试窗口
   内未发生部分成交。协议语义正确。如需"部分成交 → 撤剩余"的实证样本，请告知，
   我们将协调强制部分成交的场景（例如由 oneZero 注入对手流动性）后重跑。

3. **Parts 7–9（Corporate Actions / Positions / Collateral）SKIP**
   原因是 Inquiry 会话尚未由 oneZero 提供 `port` + `SenderCompID` + `TargetCompID`。
   我们的配置已经预留好（`conformance.redacted.yaml` 中
   `inquiry_session.enabled: false`），收到凭据后改为 `true` 即可重跑。

### 需要 oneZero 协调的用例

- **1.f** — oneZero 主动 Logout（`35=5`）
- **1.g** — 错误密码 Logon，期望 `35=3` Reject
- **1.i** — 任一侧修改 SeqNum 触发 ResendRequest（`35=2`）
- **3.d** — 大量 symbol 批量订阅的联合验证
- **3.f** — Snapshot 与 Incremental refresh 的边界
- **5.d** — 跨会话 ClOrdID 唯一性校验（请协助）
- **5.h** — Optional 的 OBO 路由（`OnBehalfOfCompID 115`）

以上任一可方便时联合执行。

### 包内文件

```
Decode-OZ-Conformance-20260522.zip
├── Conformance-Report.md          ← 正式报告 v1.2 FINAL
├── report-all.md                  ← 机器生成的逐用例汇总
├── conformance.redacted.yaml      ← 运行时配置（密码 tag 554 已脱敏）
├── quote-122821.fixlog            ← Quote 会话原始报文
└── trade-122821.fixlog            ← Trade 会话原始报文
```

`Password`（tag `554`）已全文脱敏。仅在 Logon（`35=A`）传输，不在任何其他地方保留。

请回复以下三点：
1. 上述 3 个注意点是否可接受签收，或是否需要补测；
2. Inquiry 会话的接入凭据，以便完成 Parts 7–9；
3. 7 个 `MANUAL` 用例的联合执行时间窗口。

感谢支持。

此致
Decode Trading Platform Engineering
*FIX Connectivity team*
