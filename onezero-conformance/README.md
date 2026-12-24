# oneZero FIX 4.4 一致性测试 Harness

> 配套测试用例文档：[oneZero-FIX-4.4-一致性测试计划.md](./oneZero-FIX-4.4-%E4%B8%80%E8%87%B4%E6%80%A7%E6%B5%8B%E8%AF%95%E8%AE%A1%E5%88%92.md)

---

## 一、目标

通过自研 Go 客户端连接 oneZero **Conformance Bridge (UAT)**，按官方测试计划执行 **Part 1–9 共 51 条用例**，输出可交付的 Markdown 测试报告，最终通过 oneZero 审核。

环境：UAT 一致性测试桥（`taker-conformance-uat.onezero.com:10319/10320`），不接入生产 LP；本地通过 SSH 隧道转发到 `127.0.0.1:10319/10320`。

---

## 二、目录结构（当前实际）

```
decode/onezero-conformance/
├── main.go                 # CLI 入口：-config -part -case -mode -list -report-out
├── config.go               # YAML 加载，三会话 + Inquiry + Logging
├── driver.go               # Driver：建会话、收 35=W/X/Z/8/9/AO/AP/BG/BA、Capture* 取最新
├── fixlog.go               # RawMessageHook → logs/conformance/{session}-{ts}.fixlog
├── verify.go               # 解析 .fixlog（SOH→|），FilterMsgs / Get / Has / MsgType
├── report.go               # 生成 Markdown 报告
├── part1_logon.go          # 1.a–1.i  (9)
├── part2_3_quote.go        # 2.a–2.f (6) + 3.a–3.f (6)
├── part4_5_6_order.go      # 4.a–4.e (5) + 5.a–5.h (8) + 6.a–6.e (5)
├── part7_8_9_inquiry.go    # 7.a/b (2) + 8.a/b × Pos/Coll (4) + 9.a/b/c × Pos/Coll (6)
├── configs/
│   ├── conformance.yaml.example   # 模板（提交）
│   └── conformance.yaml           # 真实凭据（gitignore）
└── README.md
```

CLI 用 `make list-conformance` 可以看到 51 条注册用例。

---

## 三、SDK 复用

`decode/utils/onezero/` 内的会话 / 行情 / 交易 / 查询客户端与生产网关同源，已具备本测试所需的全部能力：

- `35=f` (CFDDividend) 解析 + `OnCFDDividend` 回调（Part 7）
- `SessionConfig.ResetSeqNumOnLogon *bool` 三态 + `IsConnected()`（Part 1.h）
- `SessionConfig.AutoAckServerLogout` —— 收 35=5 自动回 ACK 35=5（Part 1.f）
- `SessionConfig.RawMessageHook(direction, raw)` —— 每条出入报文落 `.fixlog`（Part 2/4/6/9 自动校验依赖）
- `TradeClientConfig` / `InquiryClientConfig` 透传 `InsecureSkipVerify` + `TLSServerName`（隧道 + SNI）

---

## 四、用例覆盖矩阵（51 条，与官方 1:1 对齐）

| Part | 已实现 | 范围摘要 |
| --- | --- | --- |
| 1 | 9 (1.a–1.i) | Logon / HB / Logout / 错误密码 / ResetSeq / Resend |
| 2 | 6 (2.a–2.f) | 8/9/35 顺序、34/49/56 必填、554 仅 35=A、131 仅行情请求 |
| 3 | 6 (3.a–3.f) | 单/多品种 Subscribe / Unsubscribe / Reject / 多档 / OZ 主推 35=Z |
| 4 | 5 (4.a–4.e) | MDReqID 唯一 / 263=1 / 267≥2 + 269=0/1 / 146 计数 / 35=Y 反向匹配 |
| 5 | 8 (5.a–5.h) | a Pending、b Filled、c TIF×OrdType 矩阵、d 跨会话 ClOrdID、e 部分成交+取消、f Reject、g 主动撤、h OBO |
| 6 | 5 (6.a–6.e) | ClOrdID 唯一 / 35=D 必填 / 35=8 必填 / CumQty 终值 / OrigClOrdID 匹配 |
| 7 | 2 (7.a/b) | OZ 触发 35=f；字段级校验 |
| 8 | 4 (Pos/Coll × a/b) | 持仓/保证金请求 + 计数核对 |
| 9 | 6 (Pos/Coll × a/b/c) | ID 一致 / TotNumReports 一致 / 字段含 OZ 私有 8880-8882 |

执行方式分桶：

| 类型 | 数量 | 触发 |
| --- | --- | --- |
| **A** 自动 | 26 | `-mode auto` 即可独立完成 |
| **M** OZ 协助 | 8 | 需联调窗口（1.f / 1.h-Trade / 1.i / 3.d / 5.d / 5.e / 5.h / 7.a） |
| **S** 系统校验 | 17 | 跑完 A/M 后扫 .fixlog 一次性出结果（Part 2/4/6/9 verify） |

---

## 五、配置（`configs/conformance.yaml`）

实际 UAT 模板（已提交 `.example`，真实文件 `gitignore`）：

```yaml
quote_session:
  enabled: true
  host: "127.0.0.1"          # SSH 隧道；远端 IP 147.160.254.6
  port: 10319
  use_tls: true
  insecure_skip_verify: true                            # 桥端使用过期自签证书
  tls_server_name: "taker-conformance-uat.onezero.com"  # SNI 必须为真实域名
  sender_comp_id: "Decode_UAT_Q"
  target_comp_id: "Onezero_UAT_Q"
  username: "Decode_UAT_Q"
  password: "<UAT_PASSWORD>"
  heart_beat_int: 30
  reconnect_wait: 5s
  # 行情会话默认 141=Y（每次重置）
  log_prefix: "[Conf-Quote]"

trade_session:
  enabled: true
  host: "127.0.0.1"
  port: 10320
  use_tls: true
  insecure_skip_verify: true
  tls_server_name: "taker-conformance-uat.onezero.com"
  sender_comp_id: "Decode_UAT_T"
  target_comp_id: "Onezero_UAT_T"
  username: "Decode_UAT_T"
  password: "<UAT_PASSWORD>"
  heart_beat_int: 30
  reconnect_wait: 5s
  reset_seq_num_on_logon: false   # 交易会话约定不重置序号
  log_prefix: "[Conf-Trade]"

inquiry_session:
  enabled: false                  # oneZero 未开通 Inquiry 端口；拿到后置 true
  port: 0
  ...

inquiry:
  margin_account: ""              # Part 8 用，待 OZ 提供
  test_symbols: ["EURUSD", "GBPUSD", "XAUUSD"]
  unsupported_symbol: "ZZZNOPE"

logging:
  dir: "logs/conformance"
```

> 凭据通过环境变量注入更佳，已支持 `${VAR}` 展开。

---

## 六、SSH 隧道

```bash
# 一次性
pkill -f 'ssh -N -f -L 1031' 2>/dev/null
ssh -i ~/.ssh/id_ed25519_vts -N -f -L 10319:147.160.254.6:10319 ec2-user@13.215.120.134
ssh -i ~/.ssh/id_ed25519_vts -N -f -L 10320:147.160.254.6:10320 ec2-user@13.215.120.134

# 验证
lsof -nP -iTCP -sTCP:LISTEN | grep -E '10319|10320'
```

oneZero SSH 隧道需手动建立；跳板机与端口转发说明详见 [docs/README.md](../docs/README.md)。

---

## 七、CLI 与 Makefile

```bash
# 列出全部 51 个注册用例
make list-conformance

# 运行（默认 -mode auto，按 Part/ID 顺序）
make conformance

# 仅指定 Part / Case
go run ./onezero-conformance -part 1
go run ./onezero-conformance -case 5.b
go run ./onezero-conformance -mode assisted    # 仅 OZ 协助类
go run ./onezero-conformance -mode verify      # 不发消息，仅扫描 fixlog

# 自定义配置
go run ./onezero-conformance -config configs/conformance.yaml \
    -report-out logs/conformance/report.md
```

`Makefile` 中：

```make
CONF_CFG ?= onezero-conformance/configs/conformance.yaml
conformance:
	go build -o bin/onezero-conformance ./onezero-conformance
	./bin/onezero-conformance -config $(CONF_CFG)
list-conformance:
	go run ./onezero-conformance -list -config $(CONF_CFG)
```

---

## 八、报告与日志

- 每个会话的出/入消息原文写入 `logs/conformance/{session}-{HHMMSS}.fixlog`，SOH 替换为 `|`
- Markdown 报告默认写到 `logs/conformance/report.md`，可用 `-report-out` 覆盖
- 报告字段：用例 ID / 状态（PASS/FAIL/SKIP/PENDING）/ 证据（fixlog 行号）/ 失败样本前 N 个 tag
- Part 2/4/6/9 verify 用例**依赖** Part 3/5 先发出对应消息：建议保持默认排序（按 Part/ID）一次性跑完

---

## 九、安全与合规

- `configs/conformance.yaml`（含明文密码）和 `*.fixlog`（含 Logon Password 554）已加入根 `.gitignore`：
  ```
  onezero-conformance/configs/conformance.yaml
  onezero-conformance/logs/
  logs/conformance/
  *.fixlog
  ```
- 仓库仅保留 `configs/conformance.yaml.example`
- 报告对外发送前请人工核对 `554=`、`8881 OZAccountBalance` 等敏感字段是否需要脱敏
- 一致性测试不接入 CI，仅本地 `make conformance` 手动触发

---

## 十、执行状态

| 阶段 | 状态 | 备注 |
| --- | --- | --- |
| M1 凭据 | ✅ | UAT Q/T CompID + Password 就绪；Inquiry 端口待 OZ 开通 |
| M2 骨架 | ✅ | 51 用例全部注册；`make list-conformance` 可见 |
| M3 自跑 | 🔄 | Trade 会话 Logon 通过；Quote 会话 Logon 当前被 OZ UAT 关闭，待 oneZero 复核 |
| M4 联调 | ⏳ | 待预约 OZ 协助窗口跑 8 条 M 类 |
| M5 报告 | ⏳ | — |
| M6 审核 | ⏳ | — |

---

## 十一、与生产代码的隔离

| 维度 | 隔离方式 |
| --- | --- |
| 配置 | 独立 `onezero-conformance/configs/conformance.yaml`，与生产服务配置互不引用 |
| 入口 | 独立 `onezero-conformance/` 包，不进入生产服务构建产物 |
| 部署 | 不打 Docker，仅本地 `go run` / `go build` |
| K8s | 不创建 Deployment / Service |
| SDK 改动 | 仅新增字段 / 可选回调，向后兼容 |
| CI | 不自动跑（避免凭据泄漏） |
