# Cregis USDT 充提接入

VTS 使用 Cregis WaaS 子地址模式：交易账户分配收款地址，到账回调记账，客户申请提币并扣款，管理员审核后提交 Cregis，最终回调确认成功或失败。实际联调需要商户自己的项目配置；本次本地验证不包含真实链上转账。

## 部署和配置

1. 在支付数据库先执行 `deploy/sql/payment_safety_20261130.sql`，再执行 `deploy/sql/cregis_integration_20261201.sql`，然后发布 trade-core、trade-payment 和管理端。第一份脚本涉及支付幂等凭据、地址账户绑定和回调收件箱；第二份增加渠道 Token ID。
2. 在管理端支付渠道的系统对接配置中填写项目 ID（`channelMenchantNo`）、API Key（`channelApiKey`）、项目 Base URL（`channelApiUrl`）和 Token ID（`channelTokenId`）。Base URL 从 Cregis App 的 WaaS 项目设置复制，不默认套用统一 API 域名。Nacos 的 `cregis.*` 不是业务渠道密钥来源，实际请求使用渠道表配置。
3. 每条网络分别配置入金和出金渠道。渠道链标识 `channelNoValue` 使用项目支持币种中的 `chain_id`；`symbol` 由渠道关联汇率币种生成，例如 USDT。`channelNo` 是 VTS 内部渠道编码，可以是 `usdt_trc20`，不可当作 Cregis 币种标识。后台通道编号来自支付渠道字典，需确保对应字典项的 key 是项目实际 `chain_id`；不要选择合约地址或遗留占位值。
4. 可先保存关闭状态的渠道，再用管理员鉴权访问 `GET /trade-payment/paymentApi/channelConfig/cregisCoins?id=<渠道ID>`。它只查询币种，不创建地址、不提币。入金核对 `address_coins`，出金核对 `payout_coins`，从对应项目和网络复制 `token_id`。提币请求会自动构造 `chain_id@token_id`；USDT 的 Token ID 是代币合约，不能填 USDT 字样或原生币 ID。
5. 在 Nacos 配置公网 HTTPS 回调地址和 Cregis 实际回调源 IP。现有 `http://trade-payment:6008/...` 是容器内地址，外部供应商无法访问。项目的 API 请求 IP 白名单也要加入 VTS 服务实际出口 IP。

```yaml
callback:
  recharge:
    uri: https://payments.example.com/trade-payment/paymentApi/callbackLog/recharge
  withdrawal:
    uri: https://payments.example.com/trade-payment/paymentApi/callbackLog/withdrawal
channel:
  ipAddress: "<供应商确认的回调IP，多个用逗号分隔>"
```

若反向代理使用 `/api` 前缀，按实际网关路由调整公网 URL。代理应覆盖客户端传入的转发 IP 头，只转发可信来源信息。两个回调入口已在网关和服务内放行登录鉴权，仍要求渠道密钥验签及源 IP 白名单；无需在 URL 传 API Key。项目 ID、链和 Token ID 参与渠道匹配；回调的 currency 是供应商显示名称，不作为平台 symbol 使用。验签使用原始 JSON 中的全部字段，通过验签后再存入回调收件箱。

入金订单有效期统一为 **5 分钟**，由 `cancel.order.time` 配置，前端使用接口返回的 `canncelOrderTime` 显示倒计时；前端兜底时长也为 5 分钟。dev、test、prod 的应用默认配置均已更新，本机 Nacos dev 配置同步为 5。银行入金提交凭证后的审核流程沿用既有逻辑。已经关闭的订单不会因延长有效期自动恢复。

客户端出入金记录选择“全部账户”时省略空账户筛选；入金查询也将空字符串或空白账户 ID 视为未指定账户，仍强制限定当前登录用户。查询失败不再伪装成成功的空列表。未到账订单数据库的 `base_receipt_amount` 为 NULL，列表接口将其映射到展示金额后，框架 `BladeBeanSerializerModifier` 按全局规则把数字空值序列化为 -1，前端因此显示 -1.00；用户要求先核查原因，不将其补成 0，本次保持金额映射逻辑不变。

## Fiat / Crypto 页面与金额

入金和出金入口按 Fiat、Crypto 分类，Crypto 按币种合并网络。链上入金先选择本人交易账户并输入申请充值金额，再进入网络与付款页；网络、限额、手续费和汇率来自已有渠道配置。切换网络会清除原地址，重新查询对应渠道的账户订单；已有不同金额的待支付订单不会被静默覆盖。页面保留 5 分钟有效期，金额最多六位小数，不提供未启用或未配置的网络。

复用现有订单字段，不新增金额字段或数据库迁移：`base_order_amount` 保存申请入账金额，`order_amount` 在付款前保存应付币数、到账后记录实际转入币数，`base_receipt_amount` 仅在到账处理后记录实际净入账。客户端通过已有订单详情接口读取金额、订单号、汇率和手续费，创建订单响应不重复扩展这些字段。到账记账仍以回调实际金额计算，不能按申请金额直接加款；申请金额不会被到账金额覆盖。历史未确定金额保持 NULL，相关金额字段单独返回 null，列表显示“—”，不批量回填为 0，不修改全局数字序列化规则。

出金表单同样支持 Fiat / Crypto 分类与对应渠道选择，切换渠道清除原收款资料并重算手续费，保留原密码、验证码与管理员审核流程。用户已明确要求启用本机 TRC20 出金渠道 2001：已复用本机 USDT/USD 测试汇率，补齐渠道汇率和汇差后开启，限额 50–50,000 USD，手续费 5 USD，仍需审核。幂等配置脚本为 `deploy/sql/cregis_local_withdrawal_enable.sql`，只启用已配置完整的指定渠道，不改变余额。

## 业务验证

- 同一用户、交易账户和渠道完成一笔入金后，再创建订单应复用绑定地址；地址不得分配给其他账户。TRC20 与 ERC20 分开验证。
- 在客户端创建入金订单后向返回地址小额转账，核对订单、交易账户余额与链上流水。回调重复推送不得再次加款；签名或 Token 被改动的通知不得入账。
- 现有入金订单有超时机制。没有待支付订单、订单已超时或同一地址连续到账多笔时，未匹配通知会留在回调收件箱，需人工核对，不能将固定地址理解为任意时间无订单自动入账。
- 客户申请提币后先核对扣款已确认；管理员审核通过才调用 Cregis。接口返回渠道流水号只代表受理，最终成功以验签后的成功回调为准。
- Cregis 处理超时或响应不确定时订单保留提币中，按原订单号核对供应商结果，不重复提交或直接退款。失败终态回调才按既有流程幂等退回账户。
- 回调处理失败后每 30 秒扫描重试，最多 10 次；未匹配到账和超过重试次数的记录需人工处理。

## 费用与范围

截至 2026-12-01，官方 Free 套餐公开列出 50 个 WaaS 子地址、每月 100 笔 API 交易及每月 5 万美元出金额度，超额出金费率 0.1%；自动归集和签名是附加项。套餐免费不代表链费或附加功能免费。自动归集不在本次 VTS 业务流程内，需在 Cregis 项目中另行配置并确认费用。

接口来源：[WaaS API](https://developers.cregis.com/en/reference/waas-api/)、[项目币种](https://developers.cregis.com/en/reference/waas-api/getProjectCoins/)、[创建提币](https://developers.cregis.com/en/reference/waas-api/initiatePayout/)、[入金回调](https://developers.cregis.com/en/reference/waas-api/depositCallback/)、[价格](https://www.cregis.com/pricing)。

## OrbStack Cloudflare Tunnel

本地 Tunnel 使用独立 Compose 项目，加入现有 `vts_dev_net` 网络：

```bash
docker compose -p vts-tunnel -f deploy/docker-compose/docker-compose_cloudflared.yml up -d
docker logs --tail 30 vts-cloudflared
```

Tunnel 令牌存于仓库外的 `/Users/a1/.cloudflared/vts-tunnel.token`，文件权限为 0600，以只读文件挂载给容器；容器设置 `unless-stopped` 自动重启。令牌不写入 Compose 文件、环境变量或命令参数。更换主机时通过 `CLOUDFLARED_TOKEN_FILE`、`CLOUDFLARED_UID`、`CLOUDFLARED_GID` 指定本机路径和用户。

2026-12-01 已在 OrbStack 部署 `vts-cloudflared`，版本为 `2026.11.2`，已验证 Tunnel 注册连接和 readiness 检查通过。Cloudflare 已下发 `pay.chenwei1996.com` 的回调路径路由，源站为 `http://blade-gateway:8000`，其余路径返回 404。两个公网 HTTPS 回调入口用明确客户端标识 `VTS-Callback-Check/1.0` 探测，均返回 HTTP 200 和纯文本 `error`，符合无效签名应被拒绝的预期。默认 Python urllib 标识被 Cloudflare 以 403 / 1010 拦截，真实 Cregis 回调仍需通过小额到账验证。

在 Cloudflare 的 Tunnel 已发布应用路由中配置公网域名，回调服务源站使用 `http://blade-gateway:8000`。这是容器内可访问的 VTS 网关地址，不能填写 `localhost:18080`。回调 URL 保留 `/trade-payment/paymentApi/callbackLog/recharge` 和 `/trade-payment/paymentApi/callbackLog/withdrawal` 路径，再将完整 HTTPS URL 填入 Nacos。回调路由需允许 Cregis 的服务器请求通过；浏览器交互式 Access 登录会阻止供应商 webhook。

## 2026 年 12 月 1 日本地部署记录

已在本机 OrbStack 的 `vts` dev 项目执行两份数据库升级脚本，并部署 `trade-core`、`trade-payment`、`web-trade-crm-manager`。镜像使用 `cregis-20261201` 标签，同时更新本地 `4.7.0.RELEASE` 标签；原镜像保留为 `before-cregis-20261201`。

验证结果：两个后端服务健康状态均为 UP，管理端首页 HTTP 200，包含 Token ID 表单的已部署静态资源与本地构建产物一致。入金和提币入口分别经服务直连及管理端网关验证，无效签名均返回 HTTP 200、纯文本 `error`；币种查询接口匿名访问返回 401。验证后回调收件箱、资金幂等凭据和入金交易绑定表均为零条记录，没有通过此次部署验证发起真实充提或变更账户余额。

后台鉴权查询验证未完成：现有管理员凭据与测试配置默认值不一致。项目资料已于同日配置到本地数据库，项目支持币种接口已从运行中的支付容器调用成功（`code=00000`），确认支持 USDT-TRC20、USDT-ERC20。已配置入金渠道 1001、1002 和 TRC20 出金渠道 2001 的项目、链 ID、Token ID 及密钥。密钥未写入仓库文档或配置文件。

已将两个公网 HTTPS 回调地址写入 `vts-dev / DEFAULT_GROUP / blade-dev.yaml`，Nacos 读回一致，支付服务日志确认两个回调属性已刷新。已通过真实 Cregis API 创建一个 TRC20 地址，并用内部地址校验接口确认归属本项目。地址已作为未绑定的可分配地址保存到本地地址池，后续按既有分配流程绑定用户和交易账户；未发起链上转账。

为继续本机 dev 前端入金联调，已创建固定 `1 USDT = 1 USD` 的本地测试汇率并绑定入金渠道 1001、1002，两个入金渠道已开启；出金渠道 2001 仍关闭。已在用户现有 Chrome 登录会话中验证：入金列表显示 USDT-TRC20、USDT-ERC20；选择 TRC20 和本人交易账户后点击继续，成功生成待支付订单并展示账户绑定的收款地址、二维码及倒计时。未发起真实链上转账，到账回调、余额入账及审核提币仍待实际验证。

数据库结构备份位于 `/tmp/vts-cregis-deploy-20261201/schema-before.sql`，部署验证结果位于同目录 `verification.json`。本次 Compose 命令沿用了现有项目的两份配置，并通过同目录 `compose.cregis.yml` 指定镜像；没有重建其他微服务或基础设施。

后续真实 ERC20 小额到账测试发现，带 `?channelId=...` 的回调 URL 未正确匹配网关的免登录规则。现已按不含查询参数的路径匹配，仅两个精确回调入口免登录，管理接口仍需鉴权。真实通知重推后通过来源 IP 和原始报文验签，并进入持久化回调收件箱。原订单已超时，重试随后匹配了同账户新建订单，实际 0.100117 USDT 已记账一次，账户余额、资金流水、交易绑定和幂等凭据一致。此次同时补充链上时间必须位于订单付款有效期内的校验，防止旧转账匹配后建订单；迟到通知无法匹配原单时保留收件箱人工核对，不直接修改余额。渠道匹配与充值幂等凭据使用 Token ID，避免供应商显示名称 USDT-ERC20 与平台 symbol USDT 不一致时拒收或重复入账。


Fiat / Crypto 入口使用两张独立的标准卡片，与现有管理端按钮、字号和边框一致。链上入金表单拆分为流程控制、金额步骤、付款步骤组件；入口不再使用横跨整行的原生灰色按钮。

银行入金渠道 1003 的本机 USD/USD 同币种汇率通过 `deploy/sql/payment_local_bank_rate.sql` 补齐为 1:1，保留原有 25 USD 客户手续费。该脚本不创建收款银行资料；商户必须在 CRM 收款资源管理中配置真实且可用的收款账户。渠道没有收款资源时明确提示暂无可用收款账户，不将其误报为通道繁忙。创建与查询入金订单的错误由页面统一展示一次，避免全局提示与页面提示重复。

本机页面联调用 `deploy/sql/payment_local_bank_test_resource.sql` 显式添加招商银行测试资源，银行、户名均标注请勿转账，账号为无效占位值 `TEST-CMB-0001`。该脚本不自动加入部署初始化；仅用于本机页面验证，上线前须禁用测试资源并改用真实收款资料。
