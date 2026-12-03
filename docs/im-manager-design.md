# VTS 自研 IM 与智能客服

客户端和代理端保留原有「在线客服」按钮。桌面端点击打开右侧对话面板，移动端和 App WebView 打开当前语言的客服页。两个入口共用 React／TypeScript 会话组件。CRM 从「运营 → 消息管理 → 客服工作台」进入接待队列，也可以打开 `/:lng/msg/im-desk`。

## 业务流程

| 场景 | 实际行为 |
| --- | --- |
| 客服咨询 | 同一租户、品牌和身份复用一个进行中的客服会话。关闭后保留记录，下次咨询新建会话。 |
| 访客 | 登录、找回密码等页面可直接咨询。服务端发放 24 小时访客凭证，浏览器在当前标签页保存。登录后可在「会话记录」中手动关联，将访客会话归档到当前账号。 |
| 智能接待 | 新咨询默认由 AI 接待。优先使用同租户、品牌、语言的已发布 FAQ，未匹配时由聊天模型结合当前会话作答。只有用户主动请求人工才进入待接队列。 |
| 历史知识提取 | 后台分批处理已结束的客服会话，配对用户文字提问与紧随其后的人工文字回答，忽略系统事件。按租户、品牌、语言和问题去重，写入 CRM 知识库的未发布条目。主管可编辑、发布，发布后参与匹配。 |
| 坐席接待 | 坐席接单后可查看完整对话、转人工前的消息摘录及路由记录。接管后由负责坐席回复。支持转交、重新排队、切回 AI 和结束。坐席连续 15 分钟未刷新工作台或当前会话，后台会将会话重新排队。用户在排队期间可以继续留言。 |
| 用户私聊 | 登录用户在「会话记录 → 私聊」生成十分钟有效的一次性邀请码，另一方输入后建立会话。同租户、同品牌内支持客户与客户或代理私聊。相同双方重复建立会话会返回原会话。任一方可以屏蔽或解除自己的屏蔽。坐席权限仅覆盖客服会话。 |

会话输入框支持文字、Emoji、图片、文件和语音。录音需要浏览器麦克风权限和 HTTPS 或 localhost，可以试听、取消或随文字发送。收件人可播放语音，或按「转文字」请求转写。单次可以发送一个附件并添加说明，单个附件上限为 5 MiB（5,242,880 字节）。PNG、JPEG、GIF、WebP 可以在会话中查看，其他格式按文件下载。AI 会话保留附件；有文字说明时处理文字，仅附件时提示用户说明问题。

转写使用聊天的 OpenAI 兼容配置（同一地址、服务端密钥和模型），将音频作为 `input_audio` 发给 `chat/completions`。浏览器录制的 WebM、MP4 或 Ogg 由 IM 容器内的 FFmpeg 转为 MP3。音频输入先用已知短句校验，校验失败时界面保留播放并提示模型无法识别。识别成功后按会话和消息序号缓存，接收方重新查看时会再次校验权限。

## 服务与数据

`trade-service/im-manager` 使用 Java 17、BladeX、Spring Boot、Spring JDBC 和 MySQL 8，端口为 `6012`。Blade 网关处理登录认证，服务按认证上下文再次校验租户、身份、品牌和队列。访客接口使用独立凭证。CRM 主管可以管理品牌 AI 开关、知识条目和非默认品牌的队列成员。已有站内信、消息模板和业务通知继续由 `blade-message` 负责。

消息入库时锁定会话、分配递增序号，并在同一事务写入待处理任务。同一发送者在同一会话使用相同客户端消息 ID 重试可得到原消息。接管和转交校验会话版本。遇到要求人工的消息时先转人工。其余消息如果精确命中当前租户、品牌和语言的已发布 FAQ，用户提问和标准回复在同一事务落库。需要语义匹配或模型生成的消息由后台处理，写回前核对会话状态、版本、最新用户消息序号、知识发布状态与版本。进程中断后，其他实例可在任务租约到期后重新处理。

已登录客户端通过现有 MQTT／`trade-websocket` 的 P2P 通道接收更新信号，再凭身份和消息游标拉取正文。推送不携带聊天内容。会话打开期间每 2.5 秒补拉，CRM 待接列表每 4 秒刷新，访客也可使用 HTTP 补拉。离开页面后消息保存在 MySQL，在原会话中继续读取。

| 网关路径（浏览器请求前加 `/api`） | 用途 |
| --- | --- |
| `POST /im-manager/guest/token` | 申请访客凭证。后续访客请求带 `X-Im-Guest`。 |
| `POST /im-manager/{guest,user}/sessions`、`GET /im-manager/{guest,user}/sessions` | 新建或继续客服、分页查看会话列表。 |
| `GET /im-manager/{guest,user,desk}/sessions/{id}?after=序号` | 获取会话、最多 100 条后续消息和双方已读位置。 |
| `POST …/sessions/{id}/messages`、`PUT …/sessions/{id}/read` | 幂等发送、推进已读游标。 |
| `POST …/sessions/{id}/attachments`、`GET …/sessions/{id}/attachments/{seq}` | 用 multipart 上传 file、clientId 和可选 body；获取附件时重新校验会话读取权限。 |
| `POST …/sessions/{id}/actions` | 携带当前版本请求转人工、接单、转交、重新排队、恢复 AI 或结束。 |
| `/im-manager/user/invites`、`/im-manager/user/contacts`、`/im-manager/user/sessions/{id}/block` | 生成邀请码、接受邀请、设置屏蔽。 |
| `/im-manager/desk/sessions`、`/im-manager/desk/faq`、`/im-manager/desk/brand`、`/im-manager/desk/queue` | 接待列表、知识维护、品牌开关与队列授权。 |

完整请求字段和返回类型见 [HTTP 控制器](../trade-service/im-manager/src/main/java/org/trade/im/ImController.java) 与 [共享前端](../packages/im)。

## 配置和发布

1. 数据库部署入口在基线检查后依次加载 `im-schema.sql`、`im-menu.sql` 和 `im-faq.sql`。可重复执行。默认品牌为每个已有租户初始化三类操作说明、八种语言的 FAQ；重启不会覆盖运营编辑。生产 Compose 使用数据库部署账号运行脚本。开发和测试单独启动服务时，默认也会执行同一组随 JAR 打包的脚本。[数据库增量](../deploy/database/migrations/im-manager)
2. 启动 `im-manager` 并注册到目标环境的 Nacos。动态路由添加 `/im-manager/** → lb://im-manager`，保留 `PreserveHostHeader`。网关全局过滤器剥离服务名前缀。需要同时发布带访客白名单的 `blade-gateway` 及标注客户／代理身份的 `blade-auth`。[路由示例](nacos/routes/blade-gateway-test.json)
3. 发布客户端、代理端和 CRM。给接待角色授予 `msg:im-desk` 菜单。默认品牌向持有菜单权限的坐席开放，其他品牌需由主管把坐席加入对应队列。CRM 中可按品牌添加或发布业务问答。
4. 使用 OpenAI 兼容模型时设置 `IM_OPENAI_BASE_URL` 与 `IM_MODEL`，给 IM 容器只读挂载密钥文件，并用 `IM_MODEL_KEY_FILE` 指向容器内路径。文本问答和语音转写共用这组配置。默认本地知识匹配即可接待。需要模型辅助检索时，在服务环境配置 `IM_MODEL_URL` 为内网 Ollama 的完整 `/api/chat` 地址，`IM_MODEL` 为已安装模型。模型收到候选知识问题、当前提问和本会话最近八条文字。提问及上下文会替换常见邮箱、长数字和链接。模型返回知识条目 ID 或直接答复。[Ollama Chat 接口](https://docs.ollama.com/api/chat)

| 配置 | 默认值与作用 |
| --- | --- |
| `IM_AI_ENABLED` | `true`。全局允许 AI；品牌开关可在 CRM 独立管理。关闭品牌 AI 时提示用户稍后重试或主动请求人工。 |
| `IM_GUEST_TENANT` | `000000`。单站点部署时使用的访客租户。 |
| `IM_SITES` | 多站点可配置域名到租户、品牌的 JSON 对象，例如 `{"help.example.test":{"tenant":"000000","brand":"north"}}`。配置后应覆盖客户端、代理端及 CRM 的实际请求域名，反向代理和网关均需传递原始 Host。 |
| `IM_SCHEMA_INIT` | 开发、测试默认 `always`，生产 Compose 默认 `never`，由前置数据库部署任务初始化。 |

回归测试可从仓库根目录运行 `mvn -s .mvn/settings.xml -pl trade-service/im-manager -am -Dtest=ImFlowTest -Dsurefire.failIfNoSpecifiedTests=false test`，覆盖接管竞态、模型迟到、私聊隔离、已读、访客记录关联以及品牌授权。[回归用例](../trade-service/im-manager/src/test/java/org/trade/im/ImFlowTest.java)

## 千人在线验收与运行

容量验收使用 1,000 个不同登录身份，分别建立真实 WebSocket 连接并打开会话。每个用户每 2.5 秒补拉一次，每 30 秒发送一条消息。半数会话由 AI 命中已发布 FAQ，半数由坐席回复，十分之一的用户会用同一消息 ID 重发。压测持续 120 秒，统计读、写、坐席回复、已读和重复发送的成功数及 P95。客户端另外统计从发问到拉取到对应回复的耗时。结束后逐人核对连续的消息序号、回复数和定向推送，并核对服务端在线登记。

从仓库根目录构建并执行。脚本使用 Java 17、Node 24 和 Docker，在回环地址启动两个 IM 实例、项目的 WebSocket 服务及独立 MySQL 8、Redis、EMQX。签名密钥仅用于本次运行，模型接口和 Blade 的默认多设备策略使用本地固定响应。

```sh
mvn -s .mvn/settings.xml -pl trade-service/im-manager,trade-service/trade-websocket -am -DskipTests package
python3 tests/stress/im/run.py
```

脚本还在模型处理一条已落库的问题时强制终止负责的 JVM，由另一个 IM 实例恢复任务。最后将全部 IM 表从逻辑备份恢复到新库，逐表比较排序后的行内容。[验收脚本](../tests/stress/im/run.py)

- 客户端补拉在单条 SQL 内校验会话归属并读取新消息和游标。每个实例的数据库连接池默认最多 32 条连接，可用 `IM_DB_POOL_SIZE` 按数据库总连接预算调整。P2P 更新任务分批领取与确认，聊天正文仍可按游标完整取回。
- 每个实例默认有 4 个独立模型工作线程，通过 `IM_AI_WORKERS` 调整。数据库行锁只覆盖任务领取与结果提交。模型等待和 MQTT 发布均在事务外执行。实例中断后，45 秒租约到期，其他实例可继续处理。
- 默认排队 60 秒仍未开始处理的 AI 消息会收到稍后重试提示。可通过 `IM_AI_MAX_WAIT` 设置时长。工作台校验坐席当前账号状态和当前角色授权。浏览器收到会话权限拒绝时清除已显示的聊天内容。
- 现有 Micrometer registry 提供 `im.work.duration`、`im.work.retry`、`im.work.overdue.seconds`、`im.ai.queue.timeout` 和 `im.push.unavailable`。队列延迟指标每 10 秒采样，表示最早已到期任务超出可执行时间的秒数。推送失败时 HTTP 补拉继续工作。
- 生产 Compose 的 `im-ha` profile 可启动第二个 IM 实例，默认端口 6013，通过 `IM_REPLICA_PORT` 可调整。两个实例注册相同的 Nacos 服务名，共用数据库和消息代理。需要覆盖整机故障时，将实例分布在不同主机。应用支持优雅停机，单机双进程演练验证的是进程故障恢复。
- 发布前可在一次性 MySQL 环境执行 `bash tests/with-test-services.sh mvn -s .mvn/settings.xml -pl trade-service/im-manager -am -Dtest=ImFlowTest,ImMySqlConcurrencyTest -Dsurefire.failIfNoSpecifiedTests=false test`。包含真实 InnoDB 抢占、并发重试、模型租约和角色撤权测试。

### 2026-12-03 本地双实例实测

1,000 名登录客户全程保持 WebSocket 在线，服务端在线登记也确认了 1,000 个不同客户。500 个会话使用已发布 FAQ，另 500 个由 25 个模拟坐席接待。每名客户在 120 秒内发出 4 条问题。全部客户都收到过定向通知，逐会话核对了 4,000 条提问和 4,000 条回复，消息序号连续。测量窗口内共完成 62,996 次 HTTP 请求，失败 0 次。

| 操作 | 成功次数 | 平均每秒 | 耗时 P95 |
| --- | ---: | ---: | ---: |
| 按游标拉取会话 | 52,034 | 433.6 | 17.9 ms |
| 客户发送消息 | 4,000 | 33.3 | 142.1 ms |
| 坐席发送消息 | 2,000 | 16.7 | 99.4 ms |
| 更新已读游标 | 4,562 | 38.0 | 152.5 ms |
| 使用原消息 ID 重发 | 400 | 3.3 | 21.9 ms |

从客户开始发送到客户端读到对应回复，2,000 条 FAQ 回复的 P95 为 347.6 ms，2,000 条模拟坐席回复的 P95 为 404.4 ms。坐席脚本收到提问后立即回复，此数值不含真人处理时间。400 次重发都返回了原消息序号。独立故障演练中，强制结束执行模型任务的 JVM 后，另一实例在 45.34 秒后恢复回复，最终只持久化了一条答案。压测后将 11 张 IM 表从备份恢复到独立数据库，逐表按主键排序计算摘要，全部与原库一致。

应用和压测客户端在同一台机器运行，三个 Java 进程各使用 650 MiB 最大堆、4 个逻辑处理器配置，Docker 虚拟机获配 12 vCPU、约 15.7 GiB 内存。流量直达两个 IM 实例和一个 WebSocket 服务。这组数据覆盖上述 120 秒负载，生产网关、跨主机容灾、真实大模型吞吐和长时间稳定性仍待在目标环境验证。
