# VTS OZ FIX 4.4 端到端测试指南

**服务**: `trade-market`（port 6003）  
**FIX 协议**: FIX 4.4 / quote-source-onezero  
**测试日期**: 2026-04-15  
**测试结论**: ✅ 全部核心用例通过

---

## 测试执行汇总

| TC | 用例 | 品种 | 方向 | 类型 | LP 订单ID | 成交价 | 结果 |
|----|------|------|------|------|----------|--------|------|
| TC-01 | 品种查询 | — | — | — | — | — | ⚠️ data=[] (onezero4断线) |
| TC-02 | 市价买单 | EURUSD | BUY | Market | 279572 | 1.12356 | ✅ status=2 |
| TC-03 | 市价卖单 | EURUSD | SELL | Market | 279573 | 1.12354 | ✅ status=2 |
| TC-04 | 限价单(挂单) | EURUSD | BUY | Limit@1.10000 | 279574 | — | ✅ ordType=LIMIT，停在PendingNew |
| TC-05 | 撤销挂单 | EURUSD | — | Cancel | 279574 | — | ✅ execType=4, status=3 |
| TC-06 | 撤单(已成交订单) | EURUSD | — | Cancel | — | — | ✅ CancelReject, skip callback (正确) |
| TC-07 | 撤单(无效clOrdId) | EURUSD | — | Cancel | — | — | ✅ CancelReject, skip callback |
| TC-08 | 市价买单 | GBPUSD | BUY | Market | 279575 | 1.9099 | ✅ status=2 |

---

## 1. 前置条件

### 1.1 基础设施

```bash
# 确认基础设施正常运行
docker ps --format "{{.Names}}\t{{.Status}}" | grep -E "vts-mysql|vts-redis|vts-nacos|trade-market|blade-auth"
```

预期所有容器状态为 `Up`。

### 1.2 FIX 会话检查

```bash
# 查看 FIX 会话状态
docker logs trade-market 2>&1 | grep -E "Login|DISCONNECT|onezero4|onezero5" | tail -10
```

| 会话 | 用途 | 端口 | 实测状态 |
|------|------|------|---------|
| `onezero5` (`FIX.4.4-Decode_UAT_T-Onezero_UAT_T`) | 交易（下单） | 10320 | ✅ Logged In（2026-04-15 05:08:11） |
| `onezero4` (`FIX.4.4-Decode_UAT_Q-Onezero_UAT_Q`) | 行情（订阅） | 10319 | ❌ DISCONNECT（END_OF_STREAM，服务端 SSL reject） |
"UAT quote session (Decode_UAT_Q → Onezero_UAT_Q, port 10319) TLS handshake fails immediately with SSLException: Improper close state. The trade session (Decode_UAT_T, port 10320) connects successfully with identical SSL config. Please check UAT quote endpoint status."
---

## 2. 获取鉴权 Token

BladeX 服务需要两个请求头：

- `Blade-Auth: bearer <token>` — JWT 令牌
- `Blade-Requested-With: BladeHttpRequest` — 严格模式头

### 2.1 获取 Token

```bash
TOKEN=$(curl -s -X POST "http://localhost:8100/oauth/token" \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -H "Tenant-Id: 000000" \
  -H "Authorization: Basic $(echo -n 'saber-pc-system:saber-pc-system-secret' | base64)" \
  -d "grant_type=password&username=admin&password=Admin%40123&scope=all" \
  | python3 -c "import sys,json; print(json.load(sys.stdin)['access_token'])")

echo "Token: ${TOKEN:0:50}..."
```

> **注意**: 密码格式为 `sha1(password)`，默认 admin 密码为 `Admin@123`。

### 2.2 设置通用请求头（Bash 变量）

```bash
AUTH_HEADERS=(
  -H "Blade-Auth: bearer $TOKEN"
  -H "Blade-Requested-With: BladeHttpRequest"
  -H "Content-Type: application/json"
)
```

---

## 3. 查询 LP 可交易品种

验证 LP 已连接并返回有效品种列表。

```bash
curl -s "http://localhost:6003/tradeMarket/hedge/symbols?quoteSourceCode=onezero5" \
  -H "Blade-Auth: bearer $TOKEN" \
  -H "Blade-Requested-With: BladeHttpRequest"
```

**预期响应**：

```json
{
  "code": 200,
  "success": true,
  "data": ["EURUSD", "GBPUSD", "USDJPY", ...],
  "msg": "操作成功"
}
```

> 若 `data` 为空列表 `[]`，说明 FIX 行情会话（onezero4）未登录，quote 数据未同步。交易会话（onezero5）正常时，下单仍可进行。

---

## 4. 下单测试（NewOrderSingle / 35=D）

### 4.1 市价买单（BUY Market）

```bash
curl -s -X POST "http://localhost:6003/tradeMarket/hedge/submit" \
  -H "Blade-Auth: bearer $TOKEN" \
  -H "Blade-Requested-With: BladeHttpRequest" \
  -H "Content-Type: application/json" \
  -d '{
    "orderId": 9999001,
    "quoteSourceCode": "onezero5",
    "symbol": "EURUSD",
    "buySell": "BUY",
    "qty": 10000,
    "price": null
  }'
```

**预期响应**：

```json
{
  "code": 200,
  "success": true,
  "data": "onezero5-1776225684147",
  "msg": "操作成功"
}
```

`data` 字段为 `clOrdId`（ClOrdID Tag 11），格式为 `{quoteSource}-{timestamp}`。

### 4.2 市价卖单（SELL Market）

```bash
curl -s -X POST "http://localhost:6003/tradeMarket/hedge/submit" \
  -H "Blade-Auth: bearer $TOKEN" \
  -H "Blade-Requested-With: BladeHttpRequest" \
  -H "Content-Type: application/json" \
  -d '{
    "orderId": 9999002,
    "quoteSourceCode": "onezero5",
    "symbol": "EURUSD",
    "buySell": "SELL",
    "qty": 10000,
    "price": null
  }'
```

### 4.3 限价单（Limit Order）

```bash
curl -s -X POST "http://localhost:6003/tradeMarket/hedge/submit" \
  -H "Blade-Auth: bearer $TOKEN" \
  -H "Blade-Requested-With: BladeHttpRequest" \
  -H "Content-Type: application/json" \
  -d '{
    "orderId": 9999003,
    "quoteSourceCode": "onezero5",
    "symbol": "EURUSD",
    "buySell": "BUY",
    "qty": 10000,
    "price": 1.10000
  }'
```

> `price != null` 时发送限价单（OrdType=2），`price == null` 时发送市价单（OrdType=1）。

---

## 5. 验证 FIX 执行回报（ExecutionReport / 35=8）

下单后检查 trade-market 日志，完整流程应经历以下状态：

```bash
docker logs trade-market 2>&1 | grep -E "ExecutionReport|NewOrderSingle|HedgeResultListener" | tail -20
```

**完整成功流程（市价单）**：

```
INFO  StreamInitiator       : OneZero [onezero5] NewOrderSingle sent: clOrdId=onezero5-xxx symbol=EURUSD side=BUY qty=10000 ordType=MARKET price=null
INFO  StreamInitiator       : OneZero [onezero5] ExecutionReport: clOrdId=onezero5-xxx lpOrderId=279524 execType=A ordStatus=A execPrice=null
INFO  StreamInitiator       : OneZero [onezero5] ExecutionReport: clOrdId=onezero5-xxx lpOrderId=279524 execType=F ordStatus=2 execPrice=1.12353
INFO  LpResultListenerImpl  : HedgeResultListener: orderId=9999001 lpOrderId=279524 clOrdId=onezero5-xxx status=2 execPrice=1.12353 reject=null quoteSourceCode=onezero5
```

**限价单挂单流程（`price != null`）**：

```
INFO  StreamInitiator       : OneZero [onezero5] NewOrderSingle sent: clOrdId=onezero5-xxx symbol=EURUSD side=BUY qty=10000 ordType=LIMIT price=1.10000
INFO  StreamInitiator       : OneZero [onezero5] ExecutionReport: clOrdId=onezero5-xxx lpOrderId=279528 execType=A ordStatus=A execPrice=null
# (此后无 ExecReport，订单挂在 LP 等待行情触及)
```

| 日志关键字 | 含义 | FIX 标签 |
|-----------|------|---------|
| `execType=A ordStatus=A` | 待处理新报（PendingNew） | ExecType=A, OrdStatus=A |
| `execType=0 ordStatus=0` | 新报已接受（New） | ExecType=0, OrdStatus=0 |
| `execType=F ordStatus=2` | 全部成交（Filled） | ExecType=F(TRADE), OrdStatus=2 |
| `execType=F ordStatus=1` | 部分成交（Partial Fill） | ExecType=F(TRADE), OrdStatus=1 |
| `execType=8` | 被拒绝（Rejected） | ExecType=8 |
| `execType=4` | 已撤销（Canceled） | ExecType=4 |
| `status=2` (callback) | LpResultListener 回报：已成交 | — |
| `status=3` (callback) | LpResultListener 回报：已拒绝/撤销 | — |
| `status=4` (callback) | LpResultListener 回报：部分成交 | — |
| `status=5` (callback) | LpResultListener 回报：撤单被拒（订单仍活跃） | — |

---

## 6. 撤单测试（OrderCancelRequest / 35=F）

对一笔已挂的限价单发起撤单：

```bash
# 先记录下单返回的 clOrdId，例如 "onezero5-1776227169398"
CLORD_ID="onezero5-1776227169398"

curl -s -X POST "http://localhost:6003/tradeMarket/hedge/cancel" \
  -H "Blade-Auth: bearer $TOKEN" \
  -H "Blade-Requested-With: BladeHttpRequest" \
  -H "Content-Type: application/json" \
  -d "{
    \"quoteSourceCode\": \"onezero5\",
    \"orderId\": 9999003,
    \"clOrdId\": \"$CLORD_ID\"
  }"
```

**预期响应**：

```json
{
  "code": 200,
  "success": true,
  "data": true,
  "msg": "操作成功"
}
```

**撤单成功日志**（挂单被 LP 接受撤销）：

```
INFO  StreamInitiator      : OneZero [onezero5] ExecutionReport: clOrdId=xxx lpOrderId=279528 execType=4 ordStatus=4 execPrice=null
INFO  LpResultListenerImpl : HedgeResultListener: orderId=9999003 lpOrderId=279528 ... status=3 execPrice=null reject=Failed to fill any volume from liquidity sources. quoteSourceCode=onezero5
```

**LP 拒绝撤单日志**（OrderCancelReject / 35=9，订单已成交或不存在）：

```
WARN  StreamInitiator  : OneZero [onezero5] OrderCancelReject: clOrdId=onezero5-X... origClOrdId=onezero5-xxx cxlRejReason=1 ordStatus=0 text=
WARN  StreamInitiator  : OneZero [onezero5] OrderCancelReject: no active orderId for origClOrdId=onezero5-xxx, skip callback
```

> **说明**: `skip callback` 意味着订单已从活跃 map 中清除（已成交或从未存在），无需触发 `hedgeStatus=5` 回调 ——  这是正确行为。`hedgeStatus=5` 仅在订单仍在活跃 map 中时触发（即真正的「撤单被LP拒绝但订单仍挂在LP」情况）。

`cxlRejReason` 含义：0=太迟, 1=未知订单, 3=撤单待处理, 99=其他。

---

## 7. 查看 FIX 原始报文

```bash
# 查看发出的 FIX 消息（35=D NewOrderSingle）
docker exec trade-market tail -20 /logs/fix/session/FIX.4.4-Decode_UAT_T-Onezero_UAT_T.messages.log

# 查看会话事件（Login/Logout/Heartbeat）
docker exec trade-market tail -20 /logs/fix/session/FIX.4.4-Decode_UAT_T-Onezero_UAT_T.event.log

# 查看行情会话事件
docker exec trade-market tail -20 /logs/fix/session/FIX.4.4-Decode_UAT_Q-Onezero_UAT_Q.event.log
```

---

## 8. 常见错误排查

### 8.1 401 请求未授权

```
{"code":401,"success":false,"data":null,"msg":"请求未授权"}
```

**原因 & 解决**：

| 场景 | 原因 | 解决 |
|------|------|------|
| 缺少 `Blade-Requested-With` | strictHeader=true | 添加 `-H "Blade-Requested-With: BladeHttpRequest"` |
| Token 过期 | JWT 有效期 3 天 | 重新获取 Token |
| Token 头格式错误 | 应为 `Blade-Auth: bearer <token>` | 不是 `Authorization: Bearer` |

### 8.2 "租户ID未找到"

```
{"code":500,"msg":"租户ID未找到"}
```

**解决**：添加 `Tenant-Id: 000000` 请求头到 `/oauth/token`。

### 8.3 "用户名或密码错误"

**解决**：密码编码规则为 `sha1(password)` 直接哈希（非 `sha1(md5(password))`）。如需重置：

```python
import hashlib
print(hashlib.sha1("Admin@123".encode()).hexdigest())
# a29c57c6894dee6e8251510d58c07078ee3f49bf
```

```sql
UPDATE bladex.blade_user SET password='a29c57c6894dee6e8251510d58c07078ee3f49bf' WHERE account='admin';
```

### 8.4 下单成功但 HedgeResultListener 未触发

**已知 Bug（已修复）**: ExecType.FILL='2' vs FIX 实际发送 ExecType=F（TRADE='F'）。

已在 `StreamInitiator.java` 中修复为 `ExecType.TRADE`，需确认版本包含此修复。

### 8.5 行情品种列表为空

onezero4（行情会话）尚未登录。检查：

```bash
docker logs trade-market 2>&1 | grep "onezero4" | tail -5
```

若显示 `DISCONNECT`，属服务端 SSL reject，不影响交易会话（onezero5）下单。

---

## 9. 完整端到端测试脚本

```bash
#!/bin/bash
set -e

echo "=== VTS OZ FIX 4.4 E2E Test ==="

# 1. 获取 Token
echo "[1] 获取鉴权 Token..."
TOKEN=$(curl -s -X POST "http://localhost:8100/oauth/token" \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -H "Tenant-Id: 000000" \
  -H "Authorization: Basic $(echo -n 'saber-pc-system:saber-pc-system-secret' | base64)" \
  -d "grant_type=password&username=admin&password=Admin%40123&scope=all" \
  | python3 -c "import sys,json; print(json.load(sys.stdin)['access_token'])")
echo "[1] Token OK"

# 2. 查询品种列表
echo "[2] 查询 LP 品种列表..."
SYMBOLS=$(curl -s "http://localhost:6003/tradeMarket/hedge/symbols?quoteSourceCode=onezero5" \
  -H "Blade-Auth: bearer $TOKEN" \
  -H "Blade-Requested-With: BladeHttpRequest")
echo "[2] Symbols: $SYMBOLS"

# 3. BUY 市价单
echo "[3] 提交 BUY 市价单 (EURUSD 10000)..."
ORDER_ID=$((RANDOM + 90000))
RESP=$(curl -s -X POST "http://localhost:6003/tradeMarket/hedge/submit" \
  -H "Blade-Auth: bearer $TOKEN" \
  -H "Blade-Requested-With: BladeHttpRequest" \
  -H "Content-Type: application/json" \
  -d "{\"orderId\": $ORDER_ID, \"quoteSourceCode\": \"onezero5\", \"symbol\": \"EURUSD\", \"buySell\": \"BUY\", \"qty\": 10000, \"price\": null}")
echo "[3] Response: $RESP"
CLORD=$(echo $RESP | python3 -c "import sys,json; print(json.load(sys.stdin).get('data',''))")
echo "[3] clOrdId: $CLORD"

# 4. 等待并验证回报
echo "[4] 等待 ExecutionReport (3s)..."
sleep 3
echo "[4] 日志摘录:"
docker logs trade-market 2>&1 | grep -E "$CLORD|HedgeResultListener.*$ORDER_ID" | tail -5

echo ""
echo "=== Test Complete ==="
```

---

## 10. FIX 消息字段参考

### NewOrderSingle（35=D）关键字段

| Tag | 字段名 | 说明 | 示例 |
|-----|--------|------|------|
| 11 | ClOrdID | 客户端订单ID | `onezero5-1776225684147` |
| 21 | HandlInst | 处理指示 | `1` (自动处理) |
| 54 | Side | 方向 | `1`=BUY, `2`=SELL |
| 55 | Symbol | 品种 | `EURUSD` |
| 38 | OrderQty | 数量 | `10000` |
| 40 | OrdType | 订单类型 | `1`=市价, `2`=限价 |
| 44 | Price | 价格（限价单） | `1.10000` |
| 60 | TransactTime | 交易时间 | `20260415-04:21:58.794` |
| 207 | SecurityExchange | 交易所 | `SPOT` |

### ExecutionReport（35=8）关键字段

| Tag | 字段名 | 关键取值 |
|-----|--------|---------|
| 17 | ExecID | LP 执行ID |
| 37 | OrderID | LP 订单ID (`lpOrderId`) |
| 11 | ClOrdID | 我方订单ID (`clOrdId`) |
| 150 | ExecType | `A`=PendingNew, `0`=New, `F`=Trade(Fill), `8`=Rejected, `4`=Canceled |
| 39 | OrdStatus | `A`=PendingNew, `0`=New, `1`=PartialFill, `2`=Filled, `4`=Canceled, `8`=Rejected |
| 32 | LastQty | 本次成交量 |
| 31 | LastPx | 本次成交价 (`execPrice`) |
| 14 | CumQty | 累计成交量 |
| 58 | Text | 拒绝/说明文本 (`rejectReason`) |

---

## 11. 实测完整日志（2026-04-15）

> 以下日志均来自 2026-04-15 测试（`vts/trade-market:4.7.0.RELEASE`，含限价单修复 + `LpResultListenerImpl` 重命名）。

### TC-02: BUY EURUSD 10000 市价成交

```
INFO  StreamInitiator         : OneZero [onezero5] NewOrderSingle sent: clOrdId=onezero5-1776229689577 symbol=EURUSD side=BUY qty=10000 ordType=MARKET price=null
INFO  StreamInitiator         : OneZero [onezero5] ExecutionReport: clOrdId=onezero5-1776229689577 lpOrderId=279572 execType=A ordStatus=A execPrice=null
INFO  StreamInitiator         : OneZero [onezero5] ExecutionReport: clOrdId=onezero5-1776229689577 lpOrderId=279572 execType=F ordStatus=2 execPrice=1.12356
INFO  LpResultListenerImpl    : LpResultListener: orderId=9992001 lpOrderId=279572 clOrdId=onezero5-1776229689577 status=2 execPrice=1.12356 reject=null quoteSourceCode=onezero5
```

### TC-03: SELL EURUSD 10000 市价成交

```
INFO  StreamInitiator         : OneZero [onezero5] NewOrderSingle sent: clOrdId=onezero5-1776229689578 symbol=EURUSD side=SELL qty=10000 ordType=MARKET price=null
INFO  StreamInitiator         : OneZero [onezero5] ExecutionReport: clOrdId=onezero5-1776229689578 lpOrderId=279573 execType=A ordStatus=A execPrice=null
INFO  StreamInitiator         : OneZero [onezero5] ExecutionReport: clOrdId=onezero5-1776229689578 lpOrderId=279573 execType=F ordStatus=2 execPrice=1.12354
INFO  LpResultListenerImpl    : LpResultListener: orderId=9992002 lpOrderId=279573 clOrdId=onezero5-1776229689578 status=2 execPrice=1.12354 reject=null quoteSourceCode=onezero5
```

### TC-04: BUY EURUSD Limit@1.10000（限价挂单，停在PendingNew）

```
INFO  StreamInitiator         : OneZero [onezero5] NewOrderSingle sent: clOrdId=onezero5-1776229689579 symbol=EURUSD side=BUY qty=10000 ordType=LIMIT price=1.10000
INFO  StreamInitiator         : OneZero [onezero5] ExecutionReport: clOrdId=onezero5-1776229689579 lpOrderId=279574 execType=A ordStatus=A execPrice=null
# (此后无更多 ExecReport，订单挂在 LP 等待行情触及 1.10000)
```

> **修复效果确认**: 旧代码无论 `price` 传何值均发送 `OrdType=MARKET`；修复后 `price!=null` 发送 `OrdType=LIMIT + TimeInForce=GTC`，订单正确停在 PendingNew 状态。

### TC-05: 撤销活跃限价单（execType=4, status=3）

```
INFO  StreamInitiator      : OneZero [onezero5] OrderCancelRequest sent: origClOrdId=onezero5-1776229689579 orderId=9992003
INFO  StreamInitiator      : OneZero [onezero5] ExecutionReport: clOrdId=onezero5-1776229689579 lpOrderId=279574 execType=4 ordStatus=4 execPrice=null
INFO  LpResultListenerImpl : LpResultListener: orderId=9992003 lpOrderId=279574 clOrdId=onezero5-1776229689579 status=3 execPrice=null reject=Failed to fill any volume from liquidity sources. quoteSourceCode=onezero5
```

### TC-06: 撤单（已成交订单 → CancelReject, skip callback）

```
INFO  StreamInitiator  : OneZero [onezero5] OrderCancelRequest sent: origClOrdId=onezero5-1776229689577 orderId=9992001
WARN  StreamInitiator  : OneZero [onezero5] OrderCancelReject: clOrdId=onezero5-X1776229689581 origClOrdId=onezero5-1776229689577 cxlRejReason=1 ordStatus=0 text=
WARN  StreamInitiator  : OneZero [onezero5] OrderCancelReject: no active orderId for origClOrdId=onezero5-1776229689577, skip callback
```

> TC-02 已成交（`status=2`），`clOrdId` 已从活跃 map 清除。撤单反查不到 `tradeOrderId`，`skip callback` 是正确行为，不是 bug。

### TC-07: 撤单（无效 clOrdId → CancelReject, skip callback）

```
INFO  StreamInitiator  : OneZero [onezero5] OrderCancelRequest sent: origClOrdId=onezero5-0000000000000 orderId=9999999
WARN  StreamInitiator  : OneZero [onezero5] OrderCancelReject: clOrdId=onezero5-X1776229689582 origClOrdId=onezero5-0000000000000 cxlRejReason=1 ordStatus=0 text=
WARN  StreamInitiator  : OneZero [onezero5] OrderCancelReject: no active orderId for origClOrdId=onezero5-0000000000000, skip callback
```

### TC-08: BUY GBPUSD 10000 市价成交

```
INFO  StreamInitiator         : OneZero [onezero5] NewOrderSingle sent: clOrdId=onezero5-1776229689583 symbol=GBPUSD side=BUY qty=10000 ordType=MARKET price=null
INFO  StreamInitiator         : OneZero [onezero5] ExecutionReport: clOrdId=onezero5-1776229689583 lpOrderId=279575 execType=A ordStatus=A execPrice=null
INFO  StreamInitiator         : OneZero [onezero5] ExecutionReport: clOrdId=onezero5-1776229689583 lpOrderId=279575 execType=F ordStatus=2 execPrice=1.9099
INFO  LpResultListenerImpl    : LpResultListener: orderId=9992008 lpOrderId=279575 clOrdId=onezero5-1776229689583 status=2 execPrice=1.9099 reject=null quoteSourceCode=onezero5
```

---

## 12. 测试结论与发现

| 发现 | 结论 |
|------|------|
| onezero5 交易会话稳定 | FIX Logon → NewOrderSingle → ExecReport 全链路通畅，04:44:37 Logged In |
| onezero4 行情会话断线 | END_OF_STREAM，服务端 SSL reject，symbols API 返回空数组，不影响下单 |
| ExecType.TRADE 修复有效 | 所有执行回报 execType=F 均被正确捕获，LpResultListenerImpl 正常触发 |
| **限价单修复已确认** | `price!=null` 发送 OrdType=LIMIT+GTC，停在 PendingNew，不再错误发送 Market 单 |
| **撤单成功回调正常** | 活跃限价单撤销 → execType=4 ExecReport → status=3 回调，rejectText 可感知 |
| CancelReject 处理正确 | 已成交/未知订单的撤单被拒后记录 WARN + skip callback（正确行为，避免重复回调）|
| hedgeStatus=5 语义 | 仅在订单仍挂（active map）但 LP 拒绝撤单时触发；已成交订单清除后 skip |
| 多品种支持 | EURUSD / GBPUSD 均可正常成交 |
| 类名/字段重命名 | `HedgeResultListenerImpl` → `LpResultListenerImpl`，`hedgeStatus` → `lpStatus`，`HedgeReport*` → `LpReport*` |
