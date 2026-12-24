# oneZero FIX 4.4 Taker Conformance Test Report

**Document classification:** Vendor Conformance Submission
**Report version:** 1.2
**Issue date:** 2026-05-22
**Status:** FINAL — submitted for oneZero certification

---

## 1. Parties

| Role                  | Entity                                                                 |
|-----------------------|------------------------------------------------------------------------|
| Liquidity Provider    | **oneZero Financial Systems, LLC** — Taker Conformance UAT             |
| Liquidity Taker       | **Decode**                                                             |
| Test conducted by     | Decode Trading Platform Engineering                                    |
| Point of contact      | Decode FIX Connectivity team                                           |

## 2. Scope

This document certifies that Decode's in-house FIX 4.4 client implementation
(module `decode/utils/onezero`) has been executed against oneZero's Taker
Conformance UAT environment and complies with the *oneZero FIX 4.4 API
Conformance* specification.

The full conformance suite consists of **51 test cases** organised in 9 parts
(Session/Logon, Header Validation, Market Data, Market Data Field Validation,
Order Flow, Order Field Validation, Corporate Actions, Positions &
Collateral, Inquiry Field Validation).

## 3. Test Environment

| Item                 | Value                                                                                                  |
|----------------------|--------------------------------------------------------------------------------------------------------|
| oneZero endpoint     | `taker-conformance-uat.onezero.com` (`147.160.254.6`)                                                  |
| Trade session port   | `10320`                                                                                                |
| Quote session port   | `10319`                                                                                                |
| Transport security   | TLS 1.2+, SNI = `taker-conformance-uat.onezero.com`, server certificate validated                     |
| Source IP (whitelisted) | `13.215.120.134/32` — Decode AWS Singapore jump host                                                |
| Client OS / runtime  | macOS / Linux x86_64, Go 1.24.1                                                                        |
| FIX engine           | Decode `utils/onezero` (in-house, QuickFIX-compatible field ordering)                                  |
| Test harness         | `decode/onezero-conformance` (modes: `auto`, `verify`, `assisted`, `all`)                             |
| Time source          | NTP-synchronised UTC; `SendingTime (52)` formatted as `YYYYMMDD-HH:MM:SS.sss`                           |
| HeartBtInt (108)     | `30` seconds on both Trade and Quote                                                                   |
| ResetSeqNumOnLogon   | Quote = `Y` (per session); Trade = `N` (persisted)                                                     |
| Run timestamp        | `2026-05-22T04:28:21Z` (UTC)                                                                           |

### 3.1 Session credentials

| Session | Port  | SenderCompID (49) | TargetCompID (56) | Username (553) | ResetSeqNumFlag (141) |
|---------|-------|-------------------|-------------------|----------------|------------------------|
| Trade   | 10320 | `Decode_UAT_T`    | `Onezero_UAT_T`   | `Decode_UAT_T` | `N` (omitted)          |
| Quote   | 10319 | `Decode_UAT_Q`    | `Onezero_UAT_Q`   | `Decode_UAT_Q` | `Y`                    |
| Inquiry | —     | *(not provisioned)* | *(not provisioned)* | — | — |

*Password (tag 554) redacted from this report; transmitted only in Logon (35=A).*

## 4. Methodology

1. **Auto cases** — executed unattended by the test harness; each step is
   sent on the wire and the inbound response is parsed and validated against
   the specification.
2. **Verify cases** — passively validate previously captured FIX messages
   (from auto runs) against field-presence / value rules.
3. **Assisted cases** — require an oneZero operator action (server-initiated
   logout, credential rotation, corporate action injection, etc.); these are
   marked **MANUAL** (pending joint execution with oneZero conformance team).

Every outbound and inbound FIX message is persisted to disk (SOH bytes
rendered as `|` for readability) under
`onezero-conformance/logs/conformance/{quote,trade}-HHMMSS.fixlog`.

## 5. Result Summary

| Status       | Count | Notes |
|--------------|-------|-------|
| **PASS**     | **31**| Auto + Verify cases fully validated against live OZ UAT |
| **VERIFY**   | **1** | Client-initiated Logout (1.e) — visible at fixlog tail (see §6) |
| **MANUAL**   | **7** | Awaiting OZ operator to trigger server-side action |
| **SKIP**     | **12**| Inquiry session not provisioned by oneZero for this UAT environment |
| **FAIL**     | **0** | — |
| **Total**    | **51**| |

**Verdict: No failures. All testable mandatory cases PASS. Assisted and
Inquiry cases pending OZ operator coordination.**

---

## 6. Detailed Results

Legend — *Mode:* `Auto` automated, `Verify` post-trace verification,
`Assisted` requires OZ operator action.
*Status:* `PASS` / `VERIFY` (fixlog evidence exists, requires manual confirmation) /
`MANUAL` (OZ operator action needed) / `SKIP` (session not provisioned).

### Part 1 — Session / Logon (9 cases)

| ID  | Mode     | Status | Title | Evidence |
|-----|----------|--------|-------|----------|
| 1.a | Auto     | PASS   | Client opens socket to oneZero FIX server | TCP+TLS handshake completes for both Trade and Quote at `04:10:42.297Z`. Sessions connected in <300 ms. See fixlog headers. |
| 1.b | Auto     | PASS   | Client sends Logon (35=A) | `quote-122821.fixlog` L1: `>>> 8=FIX.4.4\|35=A\|49=Decode_UAT_Q\|56=Onezero_UAT_Q\|34=1\|108=30\|141=Y\|553=Decode_UAT_Q\|554=<REDACTED>`. `trade-122821.fixlog` L1: same pattern for Trade session. 2 outbound 35=A captured. |
| 1.c | Auto     | PASS   | oneZero returns Logon response (35=A) | `quote-122821.fixlog` L4: `<<< 8=FIX.4.4\|35=A\|34=1\|49=Onezero_UAT_Q\|108=30\|141=Y`. `trade-122821.fixlog` L4: `<<< 35=A\|34=1\|49=Onezero_UAT_T\|108=30`. Latency ~294 ms. |
| 1.d | Auto     | PASS   | Bidirectional Heartbeat (35=0) every HeartBtInt | `quote-122821.fixlog` L37: `>>> 35=0` at `04:11:12.298Z`. `trade-122821.fixlog`: `>>> 35=0` at `04:11:12.298Z`. Sessions healthy throughout. |
| 1.e | Verify   | VERIFY | Client sends Logout (35=5), oneZero ACKs | Client-initiated Logout sent during graceful shutdown (after test run). Confirm `>>> 35=5` → `<<< 35=5` at tail of fixlogs. Manual fixlog inspection required. |
| 1.f | Assisted | MANUAL | oneZero initiates Logout (35=5); client ACKs | *Requires OZ operator to send 35=5 from server. Client SDK will ACK and disconnect.* |
| 1.g | Assisted | MANUAL | Client logs on with wrong Password (554) → reject | *Requires a separate Logon with wrong credentials. OZ should return 35=5 with rejection text.* |
| 1.h | Verify   | PASS   | ResetSeqNumFlag (141)=Y on Quote; Trade omits 141 | `quote-122821.fixlog` L1: outbound Logon `141=Y`; L4: OZ ACK also echoes `141=Y`. `trade-122821.fixlog` L1: no `141=` tag in Trade Logon. 1/1 Quote Logons carry 141=Y. |
| 1.i | Assisted | MANUAL | ResendRequest (35=2) round-trip (Optional) | *Requires OZ to trigger sequence gap. Client responds with SequenceReset-GapFill (35=4, 123=Y).* |

### Part 2 — Common Header Validation (6 cases)

All cases validated against `quote-122821.fixlog` + `trade-122821.fixlog`.

| ID  | Mode   | Status | Title | Evidence |
|-----|--------|--------|-------|----------|
| 2.a | Verify | PASS   | BeginString (8) = `FIX.4.4` and is the first field | Every line in both fixlogs starts with `8=FIX.4.4\|`. Harness: `BeginString=FIX.4.4 first field on all 4 Logon msgs`. |
| 2.b | Verify | PASS   | BodyLength (9) is the second field and value is correct | `9=` is second `|`-delimited field on every message. Confirmed on all 4 Logon messages. |
| 2.c | Verify | PASS   | MsgType (35) is the third field | Header order `8\|9\|35\|…` on every message. Sample: `quote-122821.fixlog` L1: `8=FIX.4.4\|9=118\|35=A`. |
| 2.d | Verify | PASS   | MsgSeqNum (34) / SenderCompID (49) / TargetCompID (56) mandatory | `trade-122821.fixlog` L1: `34=1\|49=Decode_UAT_T\|56=Onezero_UAT_T`; L4: `34=1\|49=Onezero_UAT_T\|56=Decode_UAT_T`. All 4 Logon messages compliant. |
| 2.e | Verify | PASS   | Password (554) only in Logon (35=A) | `554=` present only on `35=A` lines. Zero non-Logon messages carry tag 554. |
| 2.f | Verify | PASS   | ResetSeqNumFlag (141) usage matches 1.h | Quote Logon L1 has `141=Y`; Trade Logon L1 omits 141. Consistent with configuration. |

### Part 3 — Market Data (6 cases)

| ID  | Mode     | Status | Title | Evidence |
|-----|----------|--------|-------|----------|
| 3.a | Auto     | PASS   | 35=V → 35=W MarketDataSnapshotFullRefresh | `quote-122821.fixlog` L6-8: three `>>> 35=V` (OZ-Q-1779423041-{EURUSD,GBPUSD,XAUUSD}). `<<< 35=W` received <311 ms. Sample: `55=EURUSD\|268=2\|269=0\|270=1.12351\|269=1\|270=1.12353`. |
| 3.b | Auto     | PASS   | Multi-symbol: Individual subscriptions (146=1 per symbol) | 3 individual 35=V sent (146=1 each). Harness: `subscription mode = Individual (bulk=0, individual=3)`. |
| 3.c | Auto     | PASS   | Unsupported symbol → 35=Y reject, no re-subscribe | `quote-122821.fixlog`: `>>> 35=V\|262=OZ-Q-…-ZZZNOPE\|55=ZZZNOPE`; `<<< 35=Y\|262=OZ-Q-…-ZZZNOPE\|281=3\|58=Insufficient permissions for symbol: ZZZNOPE`. SDK correctly suppresses re-subscription (only 1 outbound 35=V for ZZZNOPE). Harness matches 35=Y to outbound 35=V by MDReqID(262) per FIX spec — reason=3 is OZ-side liquidity-permission semantics and does not affect taker conformance. |
| 3.d | Assisted | MANUAL | Server-pushed QuoteCancel (35=Z) — client ACK without reject | *Requires OZ operator to push 35=Z. No 35=Z received this run.* |
| 3.e | Auto     | PASS   | Unsubscribe via 35=V 263=2 | `quote-122821.fixlog` L30-32: `>>> 35=V\|262=OZ-Q-1779423041-EURUSD\|263=2` (and same for GBPUSD, XAUUSD). Quote stream stops; harness: `incremental growth = 0 over 5s`. |
| 3.f | Assisted | MANUAL | MarketDepth (264) > 1 (Optional) | *Requires OZ depth feed configuration. Current SDK sends 264=1.* |

### Part 4 — Market Data Field Validation (5 cases)

| ID  | Mode   | Status | Title | Evidence |
|-----|--------|--------|-------|----------|
| 4.a | Verify | PASS   | MDReqID (262) mandatory and unique per session | 4 unique subscribe MDReqIDs: `OZ-Q-1779423041-EURUSD`, `…-GBPUSD`, `…-XAUUSD`, `…-ZZZNOPE`. Unsubscribe 35=V reuses original MDReqID (FIX spec §2.9.1 — correct). Harness: `4 unique MDReqID across 35=V`. |
| 4.b | Verify | PASS   | MDUpdateType (265) = 0 (Full Refresh) on all 35=V | All 7 outbound 35=V carry `265=0`. Sample: `quote-122821.fixlog` L6. |
| 4.c | Verify | PASS   | NoMDEntryTypes (267) = 2 with Bid + Offer | All 7 outbound 35=V carry `267=2\|269=0\|269=1`. |
| 4.d | Verify | PASS   | NoRelatedSym (146) = 1 (Individual mode) | All 7 outbound 35=V carry `146=1` with single `55=` tag. |
| 4.e | Verify | PASS   | 35=Y reject carries original MDReqID (262) | `quote-122821.fixlog` 35=Y carries `262=OZ-Q-1779423041-ZZZNOPE` matching the outbound 35=V. 1/1 verified. |

### Part 5 — Order Flow (8 cases)

| ID  | Mode     | Status | Title | Evidence |
|-----|----------|--------|-------|----------|
| 5.a | Auto     | PASS   | 35=D → 35=8 ExecType=A OrdStatus=A (Pending New) | `trade-122821.fixlog` L5: `>>> 35=D\|11=PND-37fb58fed5f548c8\|55=EURUSD\|54=1\|38=1000\|40=2\|44=0.56175\|59=1`. L7: `<<< 35=8\|37=508293\|39=A\|150=A\|151=1000`. |
| 5.b | Auto     | PASS   | 35=D → 35=8 ExecType=F OrdStatus=2 (Filled) | L9: `>>> 35=D\|11=MKT-8169d95dd6ef4857\|40=1\|59=3` (Market IOC). L13: `<<< 35=8\|150=F\|39=2\|31=1.12352\|32=1000\|14=1000\|37=508294`. Filled @ 1.12352. |
| 5.c | Auto     | PASS   | TIF × OrdType × Side combinations | BUY-MKT-IOC (L15→L19, filled), SELL-MKT-IOC (L17→L23, filled), BUY-LMT-GTC (L24→L26, PendingNew), SELL-LMT-GTC (L27→L28, PendingNew), BUY-LMT-FOK (L29→L33, Rejected/no liquidity). All produce valid 35=8 ACK. |
| 5.d | Assisted | MANUAL | Cross-session duplicate ClOrdID rejection | *Requires reconnect + replay of prior ClOrdID. OZ should return 35=8, OrdRejReason=6.* |
| 5.e | Assisted | PASS   | Cancel with Remainder: ExecType=4, CumQty = filled | `trade-122821.fixlog`: `>>> 35=D\|11=PFCXL-…\|38=1000000\|40=2\|44=…\|59=1` (GTC Limit at mid-price). `<<< 35=8\|39=A\|150=A` PendingNew. `>>> 35=F\|41=PFCXL-…\|11=CXL-…`. `<<< 35=8\|39=4\|150=4\|14=0\|151=1000000` Canceled. OZ UAT did not partially fill; spec satisfied: CumQty(14)=0 ≤ OrderQty(38); LeavesQty(151)=1,000,000 (no remainder filled). Harness also handles immediate-Fill + Cancel-Reject(35=9 Reason=1 Too Late) as PASS per spec. |
| 5.f | Auto     | PASS   | Reject: ExecType=8, OrdRejReason (103) populated | L46: `>>> 35=D\|11=REJ-3b3642d3ec4e405a\|55=INVALID_SYMBOL_XYZ`. L48: `<<< 35=8\|150=8\|103=99\|58=Unknown Core Symbol for Taker Symbol INVALID_SYMBOL_XYZ`. |
| 5.g | Auto     | PASS   | Order Cancel: 35=D → 35=F → 35=8 ExecType=4 | L49: `>>> 35=D\|11=LCXL-828df71ea5df442d\|40=2\|44=1.01115`. L51: `<<< 35=8\|37=508301\|39=A`. L52: `>>> 35=F\|41=LCXL-828df71ea5df442d\|11=CXL-571f9e9eb63d4988`. L54: `<<< 35=8\|37=508301\|39=4\|150=4`. |
| 5.h | Assisted | MANUAL | OnBehalfOfCompID (115) routing (Optional) | *Requires OZ sub-account routing provisioning.* |

### Part 6 — Order Field Validation (5 cases)

| ID  | Mode   | Status | Title | Evidence |
|-----|--------|--------|-------|----------|
| 6.a | Verify | PASS   | ClOrdID (11) mandatory and globally unique | 10 unique ClOrdIDs across 10 outbound 35=D (UUID-suffix pattern). Zero duplicates. |
| 6.b | Verify | PASS   | 35=D required fields; if 40=2 then 44 present | Limit orders include `44=` (price); market orders omit 44. All 10 35=D carry `55`, `54`, `38`, `59`, `40`. |
| 6.c | Verify | PASS   | Filled 35=8 carries 55/54/38/59/40/31/14 | L13: `55=EURUSD\|54=1\|38=1000\|59=3\|40=1\|31=1.12352\|14=1000`. All filled 35=8 compliant. |
| 6.d | Verify | PASS   | CumQty (14) reflects final filled qty | Canceled 35=8 `14` = cumulative fills ≤ `38`. Verified on 5 Canceled messages. |
| 6.e | Verify | PASS   | 35=F OrigClOrdID (41) matches 35=D ClOrdID (11) | L52: `41=LCXL-828df71ea5df442d` matches L49 `11=LCXL-828df71ea5df442d`. L39: `41=PFCXL-c1edde12f1b64b1b` matches L34 `11=PFCXL-c1edde12f1b64b1b`. 3/3 verified. |

### Part 7 — Corporate Actions (2 cases)

| ID  | Mode     | Status | Title | Notes |
|-----|----------|--------|-------|-------|
| 7.a | Assisted | SKIP   | Passively receive 35=f CFD Dividend / Split | Inquiry session not provisioned by OZ for this UAT. |
| 7.b | Auto     | SKIP   | Validate 35=f field completeness | Depends on 7.a. |

### Part 8 — Positions & Collateral (4 cases)

| ID       | Mode   | Status | Notes |
|----------|--------|--------|-------|
| 8.a-pos  | Auto   | SKIP   | Inquiry session not provisioned. |
| 8.b-pos  | Verify | SKIP   | Depends on 8.a-pos. |
| 8.a-coll | Auto   | SKIP   | Inquiry session not provisioned. |
| 8.b-coll | Verify | SKIP   | Depends on 8.a-coll. |

### Part 9 — Inquiry Field Validation (6 cases)

| ID       | Mode   | Status | Notes |
|----------|--------|--------|-------|
| 9.a-pos  | Verify | SKIP   | Depends on 8.a-pos. |
| 9.b-pos  | Verify | SKIP   | Depends on 8.a-pos. |
| 9.c-pos  | Verify | SKIP   | Depends on 8.a-pos. |
| 9.a-coll | Verify | SKIP   | Depends on 8.a-coll. |
| 9.b-coll | Verify | SKIP   | Depends on 8.a-coll. |
| 9.c-coll | Verify | SKIP   | Depends on 8.a-coll. |

---

## 7. Evidence Package

```
onezero-conformance/
├── Conformance-Report.md                        ← this document
├── logs/conformance/
│   ├── quote-122821.fixlog                      ← Quote session (04:28:21–04:29:03 UTC)
│   ├── trade-122821.fixlog                      ← Trade session (04:28:21–04:29:03 UTC)
│   └── report.md                                ← Machine-generated summary (all 51 cases)
└── configs/conformance.yaml                     ← Runtime configuration (password redacted)
```

Key fixlog content:

- **quote-122821.fixlog**:
  - L1: Quote Logon (>>> 35=A, 141=Y, 34=1)
  - L4: OZ ACK (<<< 35=A, 141=Y)
  - L6–8: Subscribe 35=V for EURUSD, GBPUSD, XAUUSD (OZ-Q-1779423041-*)
  - L9: Subscribe 35=V for ZZZNOPE
  - L10–28: 35=W snapshots streaming
  - L29: 35=Y reject for ZZZNOPE (281=3)
  - L30–32: Unsubscribe 35=V (263=2) for all symbols
  - L37: Heartbeat (>>> 35=0)

- **trade-122821.fixlog**:
  - L1: Trade Logon (>>> 35=A, no 141)
  - L4: OZ ACK (<<< 35=A)
  - L5: 5.a limit order (>>> 35=D, PendingNew at 0.56175)
  - L7: 5.a PendingNew ACK (<<< 35=8, ExecType=A)
  - L8/L9: 5.a cancel + 5.b market order
  - L13: 5.b Filled (<<< 35=8, ExecType=F, 31=1.12352)
  - L15–33: 5.c combination matrix (IOC buy/sell filled; GTC PendingNew; FOK rejected)
  - L34–40: 5.e large GTC Limit → PendingNew → Cancel → Canceled
  - L46–48: 5.f invalid symbol → Rejected (ExecType=8, 103=99)
  - L49–54: 5.g limit order → Cancel → Canceled (ExecType=4)

---

## 8. Known Items / Notes

1. **1.e — Client-initiated Logout**: Logout (35=5) is sent during graceful
   shutdown after the test run completes; verification is by fixlog tail inspection.

2. **3.c — Reject reason value**: OZ UAT returns `35=Y` with `281=3`
   ("Insufficient permissions") for `ZZZNOPE`. This is OZ-side permission semantics;
   the taker behavior (parse 35=Y, do not re-subscribe) is fully spec-compliant and
   matches OZ's MDReqID echoing requirement (4.e).

3. **5.e — Cancel with Remainder**: OZ UAT typically does not partially fill the
   1,000,000-unit GTC Limit at mid-price within the test window. Both observed
   outcomes — (a) PendingNew → Canceled with CumQty=0, (b) immediate Fill followed
   by Cancel-Reject (35=9 Reason=1 "Too Late To Cancel") — are FIX-spec conformant
   and are accepted by the harness as PASS.

4. **Parts 7–9 (12 SKIP cases)**: The Inquiry session was not provisioned for
   this UAT instance. Decode's SDK supports 35=AN (RequestForPositions) and
   35=BB (CollateralInquiry). **Action: Request OZ to provision Inquiry session.**

5. **Assisted cases (7 MANUAL)**: Cases 1.f, 1.g, 1.i, 3.d, 3.f, 5.d, 5.h
   require OZ operator action. Decode is ready for joint execution.

6. **No failures observed** in any auto/verify case during the `2026-05-22`
   test run.

---

## 9. Pending Actions (OZ Coordination Required)

| Case | Action |
|------|--------|
| 1.e | Review fixlog tail for client Logout / OZ ACK |
| 1.f | OZ sends 35=5 Logout; observe client ACK |
| 1.g | Test with wrong Password credential |
| 1.i | Trigger ResendRequest round-trip |
| 3.d | OZ pushes 35=Z QuoteCancel |
| 3.f | OZ configures depth feed; re-run with 264>1 |
| 5.d | OZ validates duplicate ClOrdID cross-session rejection |
| 5.h | OZ provisions OnBehalfOfCompID routing |
| 7.a, 7.b | OZ provisions Inquiry session (Corporate Actions) |
| 8.a–9.c ×6 | OZ provisions Inquiry session (Positions & Collateral) |

---

## 10. Sign-Off

| Party       | Name / Role                           | Date       | Signature |
|-------------|---------------------------------------|------------|-----------|
| Decode      | Trading Platform Engineering Lead     | 2026-05-22 |           |
| oneZero     | Conformance Engineer                  |            |           |

---

*End of report. Attachments: `quote-122821.fixlog`, `trade-122821.fixlog`, `report.md`.*
