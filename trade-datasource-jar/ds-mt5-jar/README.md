# MT5 原生 TCP 认证

此模块的活动登录链路移植自 [Portexa](https://github.com/AuYuHui/Portexa) 的
`packages/mt5/internal/protocol/{handshake,crypto,wire,sync,challenge}.go`。
参考本地干净源码版本：`fdfcd244c6a03fc7d25b9631638e56d60b326ae9`。
MIT 声明随 JAR 打包在 `META-INF/LICENSE-Portexa`。

## 已接入的流程

- 原生 Java Socket 直连；默认使用 251/252 扩展认证（最低 build 5916）。接入点在账户证明前关闭或返回 build 5660–5915 时，在新连接进行 0 号协商；按服务端状态选择旧版 0/1 MD5 双向认证或升级至 251/252 SHA-256 认证。
- 252 / sequence 2 的 268 字节账户证明：兼容 MD5 continuation 和 SHA-256，密码使用 UTF-16LE。
- 每次连接使用 SecureRandom 生成实例随机数和客户端挑战；使用常量时间比较校验服务端 SHA-256 证明。
- 校验状态、报文类型、序号、标志、长度及扩展边界；认证失败关闭连接，不降级到旧登录或跳过证明。
- 证明通过后以 AES-256-CBC / 零 IV / 无填充派生 256 字节会话表；收发方向分别保留滚动状态，包括压缩入站报文的反向还原。
- 首次同步从 sequence 3 开始，包含扩展 28 确认及完整市场目录请求；继续交由现有 AccountLoader / Subscriber 处理。

此移植覆盖认证与首次同步请求构建，未移植 Portexa 的看板、存储、统计、历史查询 API，亦未新增交易写入协议。
现有账户、合约和报价解析器继续使用；服务端 build 用于选择现代解析布局，并非旧认证里的独立 TradeBuild / SymBuild 协商字段。
本地模拟测试不能证明所有券商的记录布局兼容，需对目标服务器进行实际同步与订阅验证。

## 扩展 28 的本地计算依赖

Portexa 的这一部分也依赖本地 compute worker 和匹配的 MT5 终端映像，Go SDK 本身没有实现该算法。
Java 使用同样的进程输入输出协议，不调用 HTTP 解码服务。
本模块已包含 [worker 源码、Linux x86_64 / ARM64 预编译程序和匹配终端映像](native/mt5-worker/README.md)，均纳入 Git 管理。默认读取该目录下的 `compute` 和 `terminal-image`；ARM64 环境使用 `compute-linux-arm64`。也可以按 Portexa 的 [worker 构建说明](https://github.com/AuYuHui/Portexa/blob/main/docs/product-start.md#mt5-采集运行依赖) 重新构建，然后设置：

```sh
export MT5_COMPUTE_WORKER=/absolute/path/to/compute
export MT5_TERMINAL_IMAGE=/absolute/path/to/MetaTrader5Terminal
```

也可在调用 `Connect()` 前注入本地实现：

```java
client.ChallengeSolver = new TerminalChallengeWorker(workerPath, terminalImagePath);
// 自定义 ChallengeSolver 返回原始 uint64 结果（用 Java long 保存位模式）。
// login、build、服务器挑战前缀的 XOR 由 Connection 执行。
```

缺少扩展 28、worker / image 缺失、worker 失败或超时均终止登录同步。
worker 构建源码、已编译程序和终端映像均随仓库分发；部署时通过文件路径提供给 Java，不会打入 JAR。仅完成认证不能视为账户同步完成。
凭据要求非零账号和 1–32 个 UTF-16 code unit 的密码，拒绝 NUL 和无效代理对。
服务端证明验证的是密码派生材料，不能替代独立核验目标服务器地址。

## 验证

从仓库根目录运行：

```sh
mvn -pl trade-datasource-jar/ds-mt5-jar -am test
```

测试使用本地 TCP 模拟服务端和临时 worker，覆盖成功认证、证明错误、拒绝状态、版本过低、序号错误、截断报文、异常扩展、加密同步请求，以及 Portexa / 标准 AES 测试向量。
上述自动化测试不登录真实交易账号；手工联调结果记录在下文。

## 旧版接入点兼容验证（2026-11-30）

XMGlobal-MT5 2 的实测接入点为 build 5660：直接 251 握手被对端关闭，0 号协商返回成功并要求旧版 1 号账户证明。LegacyAuth 在读取状态后核对服务端 MD5 证明，再使用已验证回复里的会话表材料和交易/合约版本。VantageMarkets-Live 15 的 build 5830 接入点也通过了该分支的 MD5 双向认证，并完成下述完整同步和行情验证。

回退仅发生在提交账户证明之前；认证状态非零、服务端证明不匹配时直接失败，不切换协议重试。0 号协商要求升级时仍使用 SHA-256 扩展认证。旧版首次同步使用原有旧协议的选项和 sequence 2，扩展认证使用 sequence 3。

客户端声明的 devid 已对齐 Portexa BuildClientDeclaration 的默认值 4LK8F7J843，不再在每次连接时随机生成。使用测试账号，在 XM 上实测通过：服务端 MD5 证明校验、原生 ARM64 worker、完整首次同步结束分片、匹配账号的账户记录、公共连接 API，以及有效报价接收。真实扩展 28 挑战的 ARM64 计算结果也与原始 x86_64 worker 在完整 x86 Linux 内核中的结果一致。

新增回环测试覆盖新连接协商、旧版 MD5 服务端证明、会话表、序号、旧版同步字段、默认客户端声明、升级到 SHA-256，以及拒绝/畸形回复。重连恢复订阅时会强制重发订阅请求，使用新会话同步的品种 ID，并清除旧报价缓存，等待新报价；回归测试同时覆盖品种从新会话消失的情况。共 34 项协议测试通过。测试账号只用于临时探针，未替换当前 mt51 数据源配置；凭据不写入源码、文档或初始化 SQL。

同日使用 OrbStack 部署的修复版 SDK，在 XM 上通过公共 `Connect()`、`Disconnect()`、`Subscribe()` 和 `OnQuote` 接口完成两轮各 60 秒实测。两轮均完成完整账户同步和账号匹配，分别收到 29 次、40 次有效 EURUSD 报价回调，报价时间持续推进；重连自动恢复订阅，两次 worker 计算成功，无异常断线或无效报价回调。此结果验证了这两段观察窗口，不代表长期稳定性或原 mt51 配置已恢复。

VantageMarkets-Live 15 使用相同修复版 SDK 和接口完成两轮各 60 秒实测，分别收到 84 次、77 次有效 EURUSD 报价回调。两轮均完成完整账户同步、账号匹配和原生 worker 计算；第二轮未手动重新订阅，自动恢复订阅后报价时间和价格持续变化，无异常断线或无效报价回调。联调仅进行认证、读取和行情订阅，未执行交易操作。

LEX Market Live 的 build 6230 接入点使用另一临时测试账号对照：Java 与 Portexa Go 均在 251 握手后、252 账户证明回复中收到状态 1000，未通过认证。Go 随后报告服务端证明不匹配；Java 在非零状态处终止。此流程尚未进入扩展 28 worker、账户同步或行情订阅，具体拒绝原因需要官方终端对照或服务端日志确认。

同日在上述同一接入点换用新提供的测试账号，当前已部署 Java SDK 完成两轮各 60 秒实测，服务端同步记录返回名称 `LexMarkets-Live`。两轮均通过服务端证明校验、原生 worker 计算、完整账户同步及账号匹配，分别收到 30 次、42 次有效 EURUSD 报价回调；重连自动恢复订阅，无异常断线或无效报价回调。此前账号被拒绝的具体原因尚未确认；新账号仅用于临时只读联调，未替换现有数据源配置。
