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
mvn -pl trade-quote-source-plugins/quote-source-mt5 -am test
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

## VTS 历史 M1 适配（2026-11-30）

新增 `HistoryDayReader.read`，封装已有原生 `RequestQuoteHistoryDay` 和 `OnQuoteHistory`。历史任务串行复用独立的只读连接。超时或断线会关闭该连接，失败窗口保留游标等待重试。修正历史解码的 64 位开盘价截断、扩展字段跳过、长度溢出及记录数量检查。

这是对现有 Java 历史协议的封装，不是 Portexa 历史 API 的移植。目前仍拒绝历史容器自身的压缩格式（与外层网络报文解压不同）；不得把此错误当作休市。`Bar.Time` 保留协议原始无时区时间，调用方必须验证并配置其语义。新增的合成报文测试不等同于目标券商历史数据验证。

VTS 的 `Mt5HistoryRepair` 使用 mt51 已解析的全部订阅映射，从固定的 2024-11-30 起点向过去补、向未来追。首次启动持久化同一锚点 A、后向 B 和前向 F；最多 500 分钟的逻辑窗口通过整天响应截取，成功空响应也推进请求边界，失败不推进。M1、来源标记、完整覆盖范围的大周期及游标在同一数据库事务提交；缓存提交后刷新，失败在下一轮重试。

大周期仅采用实际由该来源返回且带 `history_source_identity` 的 M1。日线从已确认 M1 重建；周/月只从同一来源、已确认覆盖到所需终点的 D1 重算。每根派生柱记录 history_covered_until；依赖日线缺失或覆盖不足时，先由已确认 M1 重建日线，日线失败则整批回滚，周/月不得越级读取 M1。源头未返回的旧 M1 保留但不作为该来源的聚合依据；不制造空分钟，也不因空响应删除旧数据。未覆盖完整的历史桶保留原值，不能据此声称已修复。历史起点所在的不完整周/月亦需额外来源覆盖才能重算。

运行前需要依次执行 `deploy/sql/20261130_kline_repair.sql`、`deploy/sql/20261130_mt5_history.sql`（结构迁移现已支持重复执行；重复业务键仍会阻止发布），并核验 `market.kline.mt5-history.timestamp-zone` 与 `calendar-zone` 后设置 `MARKET_MT5_HISTORY_ENABLED=true`。前者解释协议无时区时间，后者定义交易日边界；不能使用当前 offset 猜测两年历史的夏令时。回拨重复分钟无法消歧时窗口停止。来源、端点、账号、品种映射、时区或起点变化拒绝复用旧计划。

未接管品种的周/月默认保持 UTC+8；升级步骤见 `docs/kline-upgrade-20261201.md`，先归档误生成的 UTC 周/月桶再从现有 M1 重建。已接管品种继续使用计划中的交易时区，不由默认日历迁移覆盖。来源后续修订已确认旧数据的再次扫描暂未实现。采集串行处理每个品种的两个窗口，长历史需要持续运行，不能保证即时完成。

OrbStack 开发配置使用 `MARKET_QUOTES_REQUIRED_DATASOURCE` 指定唯一行情源（默认 `mt51`），实时和归档都按此筛选。历史查询使用已确认的券商柱，追新与回补分别推进。当前服务器按纽约 17:00 换日，配置为 `Broker/NewYorkClose`。切换服务器时需按其时间规则设置 `MARKET_MT5_HISTORY_TIMESTAMP_ZONE` 和 `MARKET_MT5_HISTORY_CALENDAR_ZONE`。2026-12-01 使用同一服务器的官方终端按品种报价精度独立核对，两个窗口共 540 根 M1、72 根 M5 的 OHLC 均一致。

实时写入在历史计划覆盖范围之外继续聚合；已确认的历史分钟不会被迟到本地报价覆盖。实时父柱不携带完整历史覆盖标记，来源追平后才重新确认。数据库结构是所有实时写入的前置条件，采集开关不跳过迁移；新库初始化已接入，旧库缺迁移时服务在启动阶段给出明确错误。
