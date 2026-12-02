# VTS 部署指南

## 一、环境准备

### 必需基础服务

1. **Nacos** (服务注册与配置中心)
   - 版本: 2.4+
   - 端口: 8848
   - Docker 镜像: `nacos/nacos-server:v2.4.1`

2. **MySQL** (数据库)
   - 版本: 5.7+ 或 8.0+
   - 字符集: UTF-8MB4
   - SQL 脚本: `docs/sql/mysql/`

3. **Redis** (缓存)
   - 版本: 7.0+
   - 端口: 6379

4. **RabbitMQ** (消息队列)
   - 版本: 3.8+
   - 端口: 5672 (AMQP), 15672 (管理界面)

5. **XXL-Job Admin** (分布式定时任务，可选)
   - 端口: 8081

## 二、部署前置步骤：编译所有项目

### OrbStack 开发环境连通性

客户端和 CRM 入口分别为 `http://localhost:8080` 和 `http://localhost:8090`，两者的 `/api/` 经容器网络转发至网关。网关宿主机端口默认 `18080`，可用 `VTS_GATEWAY_PORT` 覆盖。MinIO 首次部署从固定版本源码构建。

CRM 的品牌素材从 `vts-crm-manager/docs/platform-assets/vts/` 只读挂载到 Nginx 的 `/usr/share/nginx/html/platform/`，运行配置由 `deploy/docker-compose/web-trade-crm-manager/platform/config.json` 单独覆盖。构建脚本会清空镜像中的 `dist/platform`，因此部署时须同时提供品牌素材和运行配置，确保展开、折叠 Logo 均可读取。

导入旧版交易库后，在仓库根目录启动 MySQL 客户端，选中本地 `bladex` 数据库，执行 `SOURCE deploy/sql/dev_symbol_sort.sql` 以更新品种排序字段和视图。

本地 `bladex` 完成业务表结构迁移后，可运行 `docker --context orbstack exec vts-mysql sh /opt/vts-seed.sh` 补充发布包中的品种、行情和通知模板。脚本需要现有业务库，不会随 MySQL 重启自动执行。账户组、交易日历等业务配置须单独核对，避免重复导入。

### 本地 MinIO 图标

首次启动本地 MinIO 并完成数据库初始化后，从仓库根目录导入发布包自带的品种、行情源及支付渠道图标：

```bash
python3 -m venv /tmp/vts-minio-icons-venv
/tmp/vts-minio-icons-venv/bin/pip install boto3
/tmp/vts-minio-icons-venv/bin/python deploy/minio_upload_icons.py --configure-payment-channels
```

开发环境客户端和 CRM 的 `imgDomain` 使用 `/trade/`，由各自 Nginx 代理至本地 MinIO，支持 localhost 和 Tunnel 域名。脚本包含黄金、白银及加密货币的文件名别名，并上传银行、USDT、TRC20 支付图标至 `upload/payment/`。匿名读取开放品种和行情源图标目录，以及这三个支付图标文件；合并访问策略时保留 MinIO 已有规则。重复执行会覆盖同名的发布包图标。

`--configure-payment-channels` 会在上传成功后对本地 `vts-mysql / bladex` 执行 `deploy/sql/payment_channel_icons.sql`，为银行和 USDT 入金、出金渠道补齐默认图标，迁移首次手工上传的旧图标路径，保留后台手动配置的其他图标。只需上传文件时省略此参数；其他本地容器或数据库使用 `--mysql-container`、`--mysql-database` 指定。MinIO 连接信息可通过 `VTS_MINIO_URL`、`VTS_MINIO_ACCESS_KEY`、`VTS_MINIO_SECRET_KEY`、`VTS_MINIO_BUCKET` 覆盖，默认沿用本地开发环境配置。

本机图片上传还需补齐数据库中的 OSS 配置：给上述命令加 `--configure-upload-storage`。此选项只修正发布包自带的 MinIO 记录，使用容器地址 `http://vts-minio:9000`、现有 `trade` 桶及传入的 MinIO 密钥，并清理该租户的 OSS 缓存、重启 `blade-resource`。Nacos 默认配置不会覆盖数据库里已启用的旧记录，因此只改 Nacos 仍可能连接到容器自己的 `127.0.0.1:9000`。

上传接口沿用原来的文件名字段，同时记录已有附件表中的上传人。客户端、CRM、代理端的上传预览通过带登录校验的 `/api/blade-resource/oss/endpoint/image` 读取私有对象；客户仅可读取自己的附件，超级管理员可查看本租户附件。无需开放凭证、认证图片所在目录的匿名读取。之前失败生成的空图片项应重新上传。

代理端本机验证构建可使用 `VTS_SKIP_SENTRY_UPLOAD=1 npm run build:vts:prod`，跳过向外部 Sentry 项目上传 sourcemap。默认构建行为保留，正式发布仍需配置有效的 Sentry 项目。

导入后可打开 `http://localhost:8080/trade/upload/symbol/XAGUSD.png` 和 `http://localhost:8080/trade/upload/payment/bank.svg` 验证。配置变更后执行 `docker compose -p vts -f deploy/docker-compose/docker-compose_dev.yml up -d --no-deps --force-recreate web-trade-system web-trade-crm-manager`，再刷新页面。

### 开仓手续费与库存费迁移

更新费用结算版本前，对本地 `bladex` 执行 `deploy/sql/trade_fee_settlement.sql`，新增已扣开仓手续费字段及库存费每日结算账本。随后部署 `trade-core`，确认“更新Redis持仓单数据完成”后启动 `trade-listener`，并部署两个前端。

执行 `deploy/sql/account_group_commission_policy.sql` 为四个账户组的 36 个品种建立独立收费配置。各组均保留黄金、SOL、ETH、LTC、DOGE 的已有费率及上下限；其余品种在标准、标准模拟、美分账户明确免手续费，在裸点账户按每手 3.50 USD 记录手续费，平仓时按手数比例扣款。0.01 手对应 0.035 USD，后台保留八位小数，页面金额按账户显示精度取舍。历史订单不补扣。

迁移保留原有品种默认配置、点差、保证金和库存费设置，不覆盖已明确配置的账户组收费策略，可重复执行。完成后清理 Redis `trade:group-symbol:conf` 中这四个账户组对应的字段，使新订单读取新策略。首次数据初始化脚本也会执行此迁移。CRM 的账户组品种表显示“免手续费／按费率收费／费率待配置”，编辑费率后会保存策略状态及平仓扣费时点。

持仓展示未结算手续费，净值计算计入未扣部分。系统兼容已按 OPEN 配置扣款的仓位，平仓时排除已扣部分，避免重复收费。

库存费沿用品种原有利率和每日乘数，每日北京时间 01:00 对此前开立且仍持有的仓位累计，非 USD 费用先换算为 USD。每日账本与持仓累计在同一事务提交，重跑不重复计费；结算异常会使任务失败，便于排查后重试。库存费仍在平仓时结算到账户余额。不要通过反复手工执行任务测试真实持仓，使用隔离测试数据验证。

### Cloudflare Tunnel 固定开发域名

在 Cloudflare 托管的 DNS 区域内选择两个子域名。先在 Zero Trust → Access 为两个开发入口设置仅允许团队成员的策略，再到 Networks → Tunnels 创建名为 `vts-orbstack` 的 Cloudflared Tunnel。为同一 Tunnel 添加两条 Published application routes。

| 域名示例 | Service | HTTP Host Header |
|---|---|---|
| `vts-dev.example.com` | `http://web-trade-system:80` | `localhost` |
| `crm-dev.example.com` | `http://web-trade-crm-manager:80` | `localhost` |

将客户端 `deploy/docker-compose/web-trade-system/platform/config.json` 的 `domain` 和 `ws` 分别设为实际的 `https://<客户端域名>` 和 `wss://<客户端域名>/websocketServer`。CRM 使用的运行配置也需指向其公网 HTTPS/WSS 入口。

在 macOS 终端仅复制 Tunnel Token 到剪贴板，然后从仓库根目录运行：

```bash
mkdir -p -m 700 ~/.cloudflared
(umask 077 && pbpaste > ~/.cloudflared/vts-tunnel.token)
chmod 600 ~/.cloudflared/vts-tunnel.token
printf '' | pbcopy
export TUNNEL_UID=$(id -u)
docker --context orbstack compose -f deploy/docker-compose/cloudflare-tunnel.yml up -d
```

在 Tunnel 状态变为 Healthy 后，用外网浏览器登录 Access，从两个域名分别访问 `/api/blade-auth/actuator/health`。核对状态为 `UP`，并在浏览器网络面板确认 `/websocketServer` 使用 `wss` 且握手返回 `101`。域名绑定随同一命名 Tunnel 保留，访问服务需要 Mac 和 OrbStack 在线。

### Maven 依赖来源

达梦 JDBC 两个版本、Kingbase JDBC、`ojdbc17` 以及其余 7 个内部制品均由 Maven 解析。私有制品仓库固定为 `rock2126/vts`。

内部托管许可确认后，在独立的私有 GitHub 仓库发布其余制品。先发布 `com.cregis:cregis-java-sdk:3.0.0` 的父 POM，再逐个发布获准的 JAR。发布者使用单独的写包凭据。以下命令从项目根目录运行，`VTS_PACKAGES_REPO` 为目标 `owner/repository`，`VTS_PACKAGES_USER` 和 `VTS_PACKAGES_TOKEN` 由凭据管理器注入。

```bash
repo_url="https://maven.pkg.github.com/${VTS_PACKAGES_REPO:?}"
publish() {
  mvn -s .mvn/settings.xml org.apache.maven.plugins:maven-deploy-plugin:3.1.4:deploy-file \
    -DrepositoryId=vts-private-deps -Durl="$repo_url" -Dfile="$1" -DpomFile="$2" -DgeneratePom=false
}
publish misc/cregis-java-sdk-3.0.0.pom misc/cregis-java-sdk-3.0.0.pom
# 对已获准的 JAR 逐一执行，例如：
publish misc/cregis-sdk-core-3.0.0.jar misc/cregis-sdk-core-3.0.0.pom
```

CI 优先从 Maven Central 下载公开依赖，缺失的制品再从当前仓库的 GitHub Packages 读取，使用 `github.actor` 和 `github.token` 认证。框架和后端共用 runner 的 Maven 本地仓库，Actions 跨运行缓存 Spring、Apache、FasterXML 和 Netty 的依赖目录。开发机设置 `VTS_PACKAGES_USER` 和具备 `read:packages` 权限的 `VTS_PACKAGES_TOKEN` 后执行 `make all`。

生产部署工作流还需要配置环境 Secret `DEPLOY_HOST`、`DEPLOY_USER`、`DEPLOY_DIR` 和 `DEPLOY_SSH_KEY`。手动运行 `VTS CI/CD` 并勾选 `deploy` 后，工作流会登录 GHCR、上传 Compose 文件并重启远程服务。

开发环境使用 `deploy/nacos_import_dev.py`，测试环境使用 `deploy/nacos_import_test.py`。两个脚本都会创建命名空间、上传全部环境配置，并绕过本机代理访问本地 Nacos。

> ⚠️ **无论选择哪种部署方式，必须先完整编译所有项目，才能构建镜像或运行 JAR 包。**

### 编译顺序

各模块存在依赖关系，必须按以下顺序编译：

```
1. bladex-framework  ← 基础框架
2. blade-common          ← 通用工具
3. blade-service-api     ← Blade 服务 API
4. trade-service-api     ← 交易服务 API
5. trade-quote-source-plugins  ← 行情源适配器
6. blade-service         ← Blade 服务集群
7. trade-service         ← 交易服务集群
```

### 执行编译

```bash
# 【推荐】在项目根目录一键完整编译
make all

# 或快速编译（并行，跳过测试和文档生成）
make quick

# 或按顺序逐步编译（排查问题用）
make compile-ordered
```

编译完成后，所有 JAR 文件位于各模块的 `target/` 目录下：

```bash
# 查看所有生成的 JAR
make list-jars
```

---

## 三、部署方式

### 方式一：Docker Compose 部署（推荐）

#### 1. 编译并构建镜像

```bash
# 第一步：完整编译所有模块（必须先执行）
make all

# 第二步：构建所有服务的 Docker 镜像
make docker-build
```

#### 2. 启动服务

**开发环境**:

```bash
cd deploy/docker-compose
docker compose -f docker-compose_dev.yml up -d
```

**测试环境**:

```bash
cd deploy/docker-compose
docker compose -f docker-compose_test.yml up -d
```

#### 3. 查看服务状态

```bash
# 查看所有容器
docker compose ps

# 查看日志
docker compose logs -f blade-gateway
docker compose logs -f trade-payment
```

#### 4. 停止服务

```bash
# 停止所有服务
docker compose down

# 停止并删除数据卷
docker compose down -v
```

---

### 方式二：直接运行 JAR 包

> ⚠️ 运行前请确保已执行 `make all` 完成全量编译。

#### 1. 配置 Nacos

配置文件位于 `docs/nacos/`，使用脚本一键导入：

```bash
# 导入开发环境配置
python3 deploy/nacos_import_dev.py

# 导入测试环境配置
python3 deploy/nacos_import_test.py
```

或手动通过 Nacos 控制台 (http://localhost:8848/nacos) 上传：

| 文件 | Namespace | Data ID | Group |
|------|-----------|---------|-------|
| `docs/nacos/blade.yaml` | vts-dev | blade.yaml | DEFAULT_GROUP |
| `docs/nacos/blade-dev.yaml` | vts-dev | blade-dev.yaml | DEFAULT_GROUP |
| `docs/nacos/routes/blade-gateway-dev.json` | vts-dev | blade-gateway-dev.json | DEFAULT_GROUP |

#### 2. 启动服务（建议顺序）

**第一步：基础服务**

```bash
# 使用环境变量指定 Nacos 地址（替换 <NACOS_HOST> 为实际地址，如 localhost 或容器 IP）
NACOS=<NACOS_HOST>:8848

# 1. 网关服务
java -Xms256M -Xmx512M -jar blade-service/blade-gateway/target/blade-gateway.jar \
  --spring.cloud.nacos.config.server-addr=${NACOS} \
  --spring.cloud.nacos.discovery.server-addr=${NACOS} \
  --spring.cloud.nacos.config.namespace=vts-dev \
  --spring.cloud.nacos.discovery.namespace=vts-dev \
  --spring.profiles.active=dev

# 2. 认证服务
java -Xms256M -Xmx512M -jar blade-service/blade-auth/target/blade-auth.jar \
  --spring.cloud.nacos.config.server-addr=${NACOS} \
  --spring.cloud.nacos.discovery.server-addr=${NACOS} \
  --spring.cloud.nacos.config.namespace=vts-dev \
  --spring.cloud.nacos.discovery.namespace=vts-dev \
  --spring.profiles.active=dev

# 3. 系统服务
java -Xms512M -Xmx1024M -jar blade-service/blade-system/target/blade-system.jar \
  --spring.cloud.nacos.config.server-addr=${NACOS} \
  --spring.cloud.nacos.discovery.server-addr=${NACOS} \
  --spring.cloud.nacos.config.namespace=vts-dev \
  --spring.cloud.nacos.discovery.namespace=vts-dev \
  --spring.profiles.active=dev
```

**第二步：交易核心服务**

```bash
# 4. 交易核心
java -Xms512M -Xmx1024M -jar trade-service/trade-core/target/trade-core.jar \
  --spring.cloud.nacos.config.server-addr=${NACOS} \
  --spring.cloud.nacos.discovery.server-addr=${NACOS} \
  --spring.cloud.nacos.config.namespace=vts-dev \
  --spring.cloud.nacos.discovery.namespace=vts-dev \
  --spring.profiles.active=dev

# 5. 行情服务
java -Xms512M -Xmx1024M -jar trade-service/trade-market/target/trade-market.jar \
  --spring.cloud.nacos.config.server-addr=${NACOS} \
  --spring.cloud.nacos.discovery.server-addr=${NACOS} \
  --spring.cloud.nacos.config.namespace=vts-dev \
  --spring.cloud.nacos.discovery.namespace=vts-dev \
  --spring.profiles.active=dev
```

**第三步：业务服务（按需启动）**

```bash
# 支付服务
java -Xms512M -Xmx1024M -jar trade-service/trade-payment/target/trade-payment.jar \
  --spring.cloud.nacos.config.server-addr=${NACOS} \
  --spring.cloud.nacos.discovery.server-addr=${NACOS} \
  --spring.cloud.nacos.config.namespace=vts-dev \
  --spring.cloud.nacos.discovery.namespace=vts-dev \
  --spring.profiles.active=dev

# WebSocket 服务
java -Xms512M -Xmx1024M -jar trade-service/trade-websocket/target/trade-websocket.jar \
  --spring.cloud.nacos.config.server-addr=${NACOS} \
  --spring.cloud.nacos.discovery.server-addr=${NACOS} \
  --spring.cloud.nacos.config.namespace=vts-dev \
  --spring.cloud.nacos.discovery.namespace=vts-dev \
  --spring.profiles.active=dev

# CRM 服务
java -Xms512M -Xmx1024M -jar trade-service/trade-crm/target/trade-crm.jar \
  --spring.cloud.nacos.config.server-addr=${NACOS} \
  --spring.cloud.nacos.discovery.server-addr=${NACOS} \
  --spring.cloud.nacos.config.namespace=vts-dev \
  --spring.cloud.nacos.discovery.namespace=vts-dev \
  --spring.profiles.active=dev
```

#### 3. 后台运行（Linux/macOS）

```bash
# 使用 nohup 后台运行
nohup java -Xms256M -Xmx512M -jar blade-gateway.jar > gateway.log 2>&1 &

# 或使用 screen
screen -S blade-gateway
java -jar blade-gateway.jar
# 按 Ctrl+A+D 退出 screen
```

---

### 方式三：systemd 服务管理（Linux 生产环境）

创建服务文件 `/etc/systemd/system/blade-gateway.service`:

```ini
[Unit]
Description=Blade Gateway Service
After=network.target

[Service]
Type=simple
User=vts
WorkingDirectory=/opt/vts
ExecStart=/usr/bin/java -Xms256M -Xmx512M -jar /opt/vts/blade-gateway.jar \
  --spring.cloud.nacos.config.server-addr=<NACOS_HOST>:8848 \
  --spring.cloud.nacos.discovery.server-addr=<NACOS_HOST>:8848 \
  --spring.cloud.nacos.config.namespace=vts-prod \
  --spring.cloud.nacos.discovery.namespace=vts-prod \
  --spring.profiles.active=prod
Restart=on-failure
RestartSec=10
StandardOutput=journal
StandardError=journal

[Install]
WantedBy=multi-user.target
```

启动服务:

```bash
# 重新加载 systemd
systemctl daemon-reload

# 启动服务
systemctl start blade-gateway

# 开机自启
systemctl enable blade-gateway

# 查看状态
systemctl status blade-gateway

# 查看日志
journalctl -u blade-gateway -f
```

---

## 四、服务依赖关系

```
基础设施层:
  ├─ vts-nacos  (8848, 9848) - 注册/配置中心
  ├─ vts-mysql  (3306)       - 数据库
  ├─ vts-redis  (6379)       - 缓存
  ├─ vts-rabbitmq (5672, 1883, 15672) - AMQP / MQTT / 管理控制台
  └─ vts-xxl-job-admin (8081)   - 分布式定时任务
       ↓
核心服务层:
  ├─ blade-gateway  (8000)  - API 网关
  ├─ blade-auth     (8100)  - 认证授权
  ├─ blade-system   (8106)  - 系统管理
  ├─ blade-log      (8103)  - 日志服务
  ├─ blade-admin    (7002)  - Spring Boot Admin
  ├─ blade-resource (8010)  - 文件/OSS
  ├─ blade-email    (8301)  - 邮件服务
  ├─ blade-message  (8167)  - 消息推送
  └─ blade-swagger  (18000) - API 聚合文档
       ↓
业务服务层:
  ├─ trade-core      (6001, WebSocket: 20010) - 交易核心
  ├─ trade-market    (6003, WebSocket: 20030) - 行情服务
  ├─ trade-payment   (6008, 60081)            - 支付服务
  ├─ trade-websocket (6004, WS: 19109)        - WebSocket
  ├─ trade-crm       (6002)                   - CRM
  ├─ trade-listener  (6005, 20050)            - 事件消费
  ├─ trade-operation (6007, 60071)            - 运营报表
  └─ trade-social    (6006, WebSocket: 20060) - 社交交易/跟单
       ↓
前端层:
  ├─ web-trade-system      (8080) - 管理后台
  └─ web-trade-crm-manager (8090) - CRM 管理端
```

Dev/Test 的 MQTT 统一由 RabbitMQ 的 `rabbitmq_mqtt` 插件提供，连接地址为 `tcp://vts-rabbitmq:1883`，使用 `spring.rabbitmq.username/password` 认证，vhost 为 `/`。Compose 挂载 `deploy/docker-compose/rabbitmq/` 下的插件列表与 MQTT 配置，健康检查同时检查 MQTT 监听端口。修改已有环境时，需同步更新 Nacos 对应的 `blade-dev.yaml` / `blade-test.yaml` 并重启 MQTT 客户端服务，使连接配置生效。

启动测试环境前，通过部署环境注入 `VTS_RABBITMQ_PASSWORD`。对已有 RabbitMQ 数据卷，使用测试用户当前的密码；`RABBITMQ_DEFAULT_PASS` 只在首次初始化时设置用户密码。

生产应用从 `vts-prod/DEFAULT_GROUP` 读取 `blade-prod.yaml`。CI 只部署应用 Compose，已有环境需把 MQTT 配置段合入线上 Nacos，保留现场的地址、主题前缀及 QoS。在共享 Nacos 中配置 RabbitMQ 认证，或在执行生产 Compose 时提供 `SPRING_RABBITMQ_USERNAME` 和 `SPRING_RABBITMQ_PASSWORD`。独立部署的 RabbitMQ 需启用 `rabbitmq_mqtt`。发布包按同机部署使用 `127.0.0.1:1883`，分机部署时填写应用可达的 RabbitMQ 地址。

新建 RabbitMQ 后，在部署目录所在主机执行 `deploy/docker-compose/rabbitmq/market-quote-policy.sh <RabbitMQ容器名>`（可选第二个参数为 vhost，默认 `/`）。策略仅匹配 WebSocket 的专用行情订阅队列，积压超过 10,000 条时丢弃队头，未送达的报价与深度在 5 秒后过期。重复执行会更新同名策略。

**启动顺序**:

1. 基础设施 → 2. 核心服务 → 3. 业务服务 → 4. 前端

---

## 五、健康检查

### 访问地址

| 服务 | 地址 | 账号 / 密码 |
|------|------|-------------|
| 管理后台 | <http://localhost:8080> | admin / a123456 |
| CRM 管理端 | <http://localhost:8090> | admin / a123456 |
| Nacos 控制台 | <http://localhost:8848/nacos> | nacos / nacos |
| API 网关 / Swagger | <http://localhost:8000/doc.html> | — |
| Spring Boot Admin | <http://localhost:7002> | — |

**其他内置账号：**

| 账号 | 密码 | 说明 |
|------|------|------|
| admin | a123456 | 超级管理员 |
| manager | manager | 高级经理 |

### 健康检查接口

```bash
# 网关健康检查
curl http://localhost:8000/actuator/health

# Nacos 服务列表
curl http://localhost:8848/nacos/v1/ns/instance/list?serviceName=blade-gateway
```

---

## 六、常见问题

### 1. 服务无法注册到 Nacos

- 检查 Nacos 地址和端口
- 确认 namespace 配置正确
- 检查网络连通性

### 2. 数据库连接失败

- 检查 MySQL 是否启动
- 确认数据库用户名密码正确
- 检查数据库字符集为 UTF-8MB4

### 3. 内存不足

- 调整 JVM 参数 `-Xms` 和 `-Xmx`
- 生产环境建议每个服务至少 512MB-1GB

### 4. 端口冲突

- 检查端口占用: `lsof -i :8000`
- 修改配置文件中的端口

---

## 七、监控与日志

### 日志位置

- Docker 部署: `./logs/{service-name}/`
- JAR 部署: 当前目录或配置的日志路径

### 查看日志

```bash
# Docker 日志
docker logs -f blade-gateway

# 本地日志
tail -f logs/blade-gateway/blade.log
```

---

## 八、更新部署

```bash
# 1. 停止服务
docker compose down
# 或
systemctl stop blade-gateway

# 2. 更新代码并编译
git pull
make all

# 3. 重新构建镜像（Docker）
make docker-build

# 4. 启动服务
docker compose up -d
# 或
systemctl start blade-gateway
```

---

## 九、安全配置

### 生产环境建议

1. 修改默认密码
2. 配置 HTTPS
3. 限制 IP 访问
4. 启用防火墙
5. 定期备份数据库

### Nacos 安全

```yaml
# application.yml
spring:
  cloud:
    nacos:
      discovery:
        username: nacos
        password: your-secure-password
      config:
        username: nacos
        password: your-secure-password
```

---

## 十、网关架构说明（nginx + blade-gateway 双层）

### 架构分层

生产环境流量路径：

```
公网客户端
    │  HTTPS
    ▼
  nginx（外层）            ← 连接层
    │  HTTP
    ▼
blade-gateway（内层）     ← 业务路由层
    │  HTTP / gRPC
    ▼
各微服务（blade-system / trade-core / trade-payment …）
```

### 职责划分

| 层 | 职责 |
|---|---|
| **nginx（外层）** | SSL/TLS 终止、静态资源托管、多实例负载均衡、WebSocket Upgrade 头处理、慢客户端缓冲、防 DDoS/限速、零中断重启 |
| **blade-gateway（内层）** | 路由转发、Token/OAuth2 身份验证、鉴权、灰度路由、Sentinel 限流、请求/响应日志追踪 |

### 为什么需要两层？

1. **SSL 卸载**：nginx 做 HTTPS→HTTP，blade-gateway 只处理内网明文 HTTP，无需在 Java 代码中管理证书和 TLS 握手。

2. **慢客户端保护**：nginx 先缓冲慢速客户端的完整请求体，再一次性转发给 gateway。避免客户端上传慢（如移动网络）时长期占用 gateway 的 Reactor 线程资源。

3. **多 gateway 实例负载均衡**：生产环境部署多个 blade-gateway 实例时，nginx 做第一层负载均衡（轮询/IP hash）；blade-gateway 内部再通过 Ribbon/LoadBalancer 路由到各微服务实例。

4. **WebSocket 稳定性**：nginx 对 `Upgrade: websocket` / `Connection: Upgrade` 头有完整支持，长连接保活、断线重连比 Spring WebFlux（Reactor Netty）更成熟可靠。

5. **静态资源**：前端 dist 包直接由 nginx 服务（sendfile 零拷贝），不经过 JVM，延迟更低、CPU 占用更小。

6. **零中断发布**：升级 blade-gateway 时，nginx 可先摘流（`upstream` 权重降为 0），等新实例健康后再切流，整个过程对客户端无感知。

### nginx 参考配置片段

```nginx
upstream blade_gateway {
    server 172.36.0.61:8000 weight=1;
    keepalive 64;
}

server {
    listen 443 ssl;
    server_name your-domain.com;

    ssl_certificate     /etc/nginx/ssl/your.crt;
    ssl_certificate_key /etc/nginx/ssl/your.key;

    # 静态资源（前端 dist）
    location / {
        root /var/www/vts-client/dist;
        try_files $uri $uri/ /index.html;
    }

    # API 转发给 blade-gateway
    location /api/ {
        proxy_pass http://blade_gateway/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;
    }

    # WebSocket 转发
    location /websocketServer {
        proxy_pass http://blade_gateway;
        proxy_http_version 1.1;
        proxy_set_header Upgrade $http_upgrade;
        proxy_set_header Connection "upgrade";
        proxy_read_timeout 3600s;
    }
}
```

---

## 十一、数据初始化 / 常用运维 SQL

### 0. 容器名称与 Redis 连接速查

| 容器 | 名称 | 备注 |
|------|------|------|
| MySQL | `vts-mysql` | 端口 3306，root/root，库 bladex |
| Redis | `vts-redis` | 端口 6379，密码 `blade` |
| Nacos | `vts-nacos` | 端口 8848，nacos/nacos |

```bash
# 连接 Redis CLI
docker exec -it vts-redis redis-cli -a blade

# 连接 MySQL CLI
docker exec -it vts-mysql mysql -uroot -proot bladex
```

---

### 1. 给角色批量授权所有菜单

**场景**：初始化部署后，或新增菜单后，需要将全部菜单授权给 `administrator` 角色。

```sql
-- 查询 administrator 角色 ID
SELECT id, role_name, role_alias FROM blade_role WHERE role_alias = 'administrator' AND is_deleted = 0;
-- 结果示例：id = 1123598816738675201

-- 查看菜单缺口（执行前先确认缺失数量）
SELECT 
  (SELECT COUNT(*) FROM blade_menu WHERE is_deleted=0) AS total_menus,
  (SELECT COUNT(*) FROM blade_role_menu WHERE role_id=1123598816738675201) AS admin_assigned,
  (SELECT COUNT(*) FROM blade_menu WHERE is_deleted=0 AND id NOT IN (
    SELECT menu_id FROM blade_role_menu WHERE role_id=1123598816738675201
  )) AS missing;

-- 批量插入缺失的菜单权限
SET @role_id = 1123598816738675201;
SET @base_id = 1914400000000000000;  -- 确保比现有 max(id) 大
SET @rownum = 0;

INSERT INTO blade_role_menu (id, menu_id, role_id)
SELECT 
  (@base_id + (@rownum := @rownum + 1)) AS id,
  m.id AS menu_id,
  @role_id AS role_id
FROM blade_menu m
WHERE m.is_deleted = 0
  AND m.id NOT IN (
    SELECT menu_id FROM blade_role_menu WHERE role_id = @role_id
  );

SELECT ROW_COUNT() AS inserted_count;
```

> ⚠️ **注意**：`@base_id` 需要大于 `SELECT MAX(id) FROM blade_role_menu` 的值，避免主键冲突。

---

### 2. 给角色授权 API Scope（解决菜单跳转回登录页）

**场景**：某菜单点击后跳回登录页，HTTP 返回 401。根因是该角色缺少 `blade_role_scope` 中的 API 权限记录（BladeX `@PreAuth("hasPermission(...)")`）。

**诊断步骤**：

```sql
-- 1. 确认角色 ID
SELECT id, role_name, role_alias FROM blade_role WHERE is_deleted = 0;

-- 2. 查找目标菜单对应的 scope_api 记录
SELECT id, api_path, scope_name FROM blade_scope_api WHERE scope_name LIKE '%delayUser%';

-- 3. 检查角色是否已有该 scope 授权（scope_category=2 为 API Scope）
SELECT * FROM blade_role_scope
WHERE role_id = <ROLE_ID> AND scope_category = 2
  AND scope_id IN (SELECT id FROM blade_scope_api WHERE scope_name LIKE '%目标功能%');
```

**修复**：插入缺失的授权行，再清除 Redis 中的 apiScope 缓存：

```sql
-- 插入缺失的 scope 授权（替换实际 scope_id 和 role_id）
INSERT INTO blade_role_scope (id, scope_category, scope_id, role_id) VALUES
  (<NEW_ID_1>, 2, <SCOPE_ID_1>, <ROLE_ID>),
  (<NEW_ID_2>, 2, <SCOPE_ID_2>, <ROLE_ID>);
```

```bash
# 清除对应角色的 apiScope Redis 缓存
docker exec -i vts-redis redis-cli -a blade KEYS "*apiScope*" \
  | grep -v Warning \
  | xargs -r docker exec -i vts-redis redis-cli -a blade DEL
```

---

### 3. 清除 Redis 租户菜单缓存

**场景**：修改了租户套餐或菜单配置后，Redis 中的旧缓存导致菜单不刷新。

```bash
# 清除租户套餐缓存（tenant 000000 = 平台默认租户）
docker exec vts-redis redis-cli -a blade DEL \
  "blade:sys::tenant:packageId:000000" \
  "blade:sys::tenant:tenantId:000000"

# 清除所有菜单路由缓存
docker exec vts-redis redis-cli -a blade KEYS "blade:sys::menu:auth:routes*" \
  | xargs docker exec -i vts-redis redis-cli -a blade DEL
```

---

---

### 4. 修复 MySQL 字符集排序规则冲突

**场景**：SQL 报错 `Illegal mix of collations (utf8mb4_0900_ai_ci, IMPLICIT) and (utf8mb4_unicode_ci, IMPLICIT)`，通常是旧表用 `utf8mb4_unicode_ci`，新表用 MySQL 8.0 默认的 `utf8mb4_0900_ai_ci`。

```sql
-- 查看各表的 collation
SELECT TABLE_NAME, TABLE_COLLATION
FROM information_schema.TABLES
WHERE TABLE_SCHEMA = 'bladex'
ORDER BY TABLE_COLLATION;

-- 统一转换为 utf8mb4_0900_ai_ci（示例：blade_country）
ALTER TABLE blade_country
  CONVERT TO CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
```

若不方便改表，也可在 JOIN 中加 `COLLATE`：

```xml
<!-- ClientMapper.xml 示例 -->
LEFT JOIN blade_country AS co ON c.country = co.abbr COLLATE utf8mb4_0900_ai_ci
```

---

### 5. 批量补全新增 API Scope 授权（解决点击功能页退出登录）

**场景**：新部署或新增接口后，某页面的操作按钮（如「配置」、「详情」）一点就退出登录，网关日志出现 `401`。

**根因**：BladeX `@PreAuth("hasPermission(...)")` 通过 `blade_scope_api` + `blade_role_scope` 联合校验 API 权限。新增的 `blade_scope_api` 记录没有对应授权到角色，导致 401 → 前端误判为 token 失效触发退出。

**诊断**：

```bash
# 查看网关日志，确认是哪个接口返回 401
docker logs blade-gateway --since 5m 2>&1 | grep -E "401|403"
```

```sql
-- 检查该接口对应的 scope_api 是否已授权给 administrator
SELECT sa.id, sa.scope_name, sa.scope_path, sa.resource_code,
       rs.id AS role_scope_id
FROM blade_scope_api sa
LEFT JOIN blade_role_scope rs ON rs.scope_id = sa.id AND rs.role_id = 1123598816738675201 AND rs.scope_category = 2
WHERE sa.scope_path LIKE '%quoteSource%'   -- 替换关键词
ORDER BY rs.id IS NULL DESC;
-- role_scope_id 为 NULL 的行即未授权
```

**修复**：将目标模块下所有缺失的 scope 一次性补全：

```sql
-- 以 quoteSource 模块为例，替换 LIKE 条件中的关键词即可复用
SET @role_id = 1123598816738675201;
SET @base_id = 1914500000000000000;  -- 需大于 SELECT MAX(id) FROM blade_role_scope
SET @rownum = 0;

INSERT INTO blade_role_scope (id, scope_category, scope_id, role_id)
SELECT
  (@base_id + (@rownum := @rownum + 1)) AS id,
  2 AS scope_category,
  sa.id AS scope_id,
  @role_id AS role_id
FROM blade_scope_api sa
WHERE (sa.scope_path LIKE '%quoteSource%' OR sa.resource_code LIKE '%quoteSource%')
  AND sa.id NOT IN (
    SELECT scope_id FROM blade_role_scope WHERE role_id = @role_id AND scope_category = 2
  );

SELECT ROW_COUNT() AS inserted;
```

**清缓存**（必须，否则 Redis 中旧授权数据不刷新）：

```bash
docker exec -i vts-redis redis-cli -a blade KEYS "*apiScope*" \
  | grep -v Warning \
  | xargs -r docker exec -i vts-redis redis-cli -a blade DEL
```

> ⚠️ `@base_id` 需大于 `SELECT MAX(id) FROM blade_role_scope` 的值。每次新增接口后都需执行此操作。

---

---

### 6. 交易账户号段 & 客户组规划

**场景**：手动向 `trade_account` 插入初始账户，或规划新账户号段时参考。

---

#### 账户类型说明

> MC Prime 提供标准帐户、美分帐户和裸点账户，满足专业且多样化的投资需求。

| 账户类型 | group_code | abbr | 平台 | 标签 | 特点 |
|---------|-----------|------|------|------|------|
| 标准帐户 | `stp_mt5_real` | STP | MT5 | 建议 | 最热门，适合所有交易者，支持跟单 |
| 裸点账户 | `raw_mt5_real` | RAW | MT5 | 专业 | 原始点差 + 手续费，适合专业投资者 |
| 美分帐户 | `usc_mt5_real` | USC | MT5 | — | 微手数，低门槛入门 |
| 标准模拟 | `stp_mt5_demo` | STP | MT5 | — | 虚拟 $10,000 资金，免费练习 |

---

#### 账户规格对比

| 规格 | 标准帐户 | 经典帐户 | 裸点账户 | 美分帐户 |
|------|---------|---------|---------|---------|
| **最低入金金额** | 50 USD | 50 USD | 取决于支付系统（限时 $0 起） | 50 USD |
| **点差** | 0.2 点起 | 0.2 点起 | 0.0 点起 | 0.2 点起 |
| **手续费** | $0 | $0 | $7（最高 $3.50/手双边） | $0 |
| **最大杠杆** | 1:500 | 1:200 | 1:200 | 1:200 (MT5) / 1:500 (MT4) |
| **品种** | 外汇，大宗商品，数字货币，指数 | 外汇，大宗商品，数字货币，指数 | 外汇，大宗商品，数字货币，指数 | 外汇，大宗商品，数字货币，指数 |
| **最小下单手数** | 0.01 | 0.01 | 0.01 | 0.01 |
| **最大下单手数** | 20手（数字货币 5手） | 20手（数字货币 5手） | 20手（数字货币 5手） | 20手（数字货币 5手） |
| **最大头寸数量** | 100 | 100 | 100 | 100 |
| **对冲保证金** | 50% | 50% | 50% | 50% |
| **爆仓** | 30%（休市前 30 分钟，保证金要求提高至 200%） | 30%（休市前 30 分钟，保证金要求提高至 200%） | 30%（休市前 30 分钟，保证金要求提高至 200%） | 30%（休市前 30 分钟，保证金要求提高至 200%） |
| **订单执行** | 市价执行，限价执行 | 市价执行，限价执行 | 市价执行，限价执行 | 市价执行，限价执行 |
| **支持跟单** | ✅ | — | — | — |

---

#### 账户号段设计规则

| 号段前缀 | 账户类型 | group_code | 说明 |
|----------|---------|------------|------|
| `1XXXXXXXX` | 标准帐户（真实） | `stp_mt5_real` | STP + MT5，真实入金账户 |
| `3XXXXXXXX` | 裸点账户（真实） | `raw_mt5_real` | RAW + MT5，真实入金账户 |
| `4XXXXXXXX` | 美分帐户 MT5（真实） | `usc_mt5_real` | USC + MT5，真实入金账户 |
| `9XXXXXXXX` | 标准模拟 | `stp_mt5_demo` | 虚拟资金练习，初始余额 $10,000 |

---

#### 客户组 → 账户组映射关系

注册时依据 `crm_client_group.account_group_id` 自动创建对应账户：

| 客户组名称 | code | group_code | 真实账户组 | 模拟账户组 |
|-----------|------|-----------|-----------|-----------|
| Standard 客户组 | `STANDARD` | `stp_mt5_real` | 标准帐户 STP/MT5 | 标准模拟 ($10k) |
| Raw 客户组 | `RAW` | `raw_mt5_real` | 裸点账户 RAW/MT5 | 标准模拟 ($10k) |
| Cent MT5 客户组 | `USC_MT5` | `usc_mt5_real` | 美分帐户 USC/MT5 | 标准模拟 ($10k) |
| Demo 体验组 | `DEMO` | `stp_mt5_demo` | — | 标准模拟 ($10k) |

> `trade_account_group.is_simulate=0` 为真实账户，`is_simulate=1` 为模拟账户。  
> 所有客户组的模拟账户共享 `stp_mt5_demo` 账户组。

---

#### 初始化示例（手动插入测试账户）

```sql
-- 为客户 client_id=1775376544697000999 插入真实账户（标准帐户）
INSERT INTO trade_account (id, client_id, account_group_id, name, money, status, is_deleted, create_time, update_time)
VALUES (110000001, 1775376544697000999, 1, 'Standard', 0.00, '1', 0, NOW(), NOW());

-- 为同一客户插入模拟账户（标准模拟）
INSERT INTO trade_account (id, client_id, account_group_id, name, money, status, is_deleted, create_time, update_time)
VALUES (910000001, 1775376544697000999, 6, 'Standard Demo', 10000.00, '1', 0, NOW(), NOW());
```

> ⚠️ 正常情况下账户由注册流程自动创建：`ClientRegisterApiController.clientSave()` → `accountClient.addAccount()`，根据 `crm_client_group.account_group_id` 分配账户组。

---

### 7. 外汇交易品种夏/冬令时切换（DST）

**场景**：美国、欧洲、英国每年两次夏/冬令时切换，导致交易品种的开收市时间（GMT+8）偏移；需更新 `trade_symbol_conf` 表并清除 Redis 行情缓存。

**脚本位置**：`deploy/sql/forex_trading_hours_dst_fix.sql`

#### 涵盖品种（29 个，按组分类）

| 组 | 品种 | DST 时区 |
|----|------|----------|
| **A** | 20 外汇对 + USOIL + NAS100/US30/US500/JPN225 | 美国 EDT/EST |
| **B** | XAUUSD、XAGUSD | 美国 EDT/EST |
| **C** | GER30 | 欧洲 CEST/CET |
| **C** | UKOIL | 英国 BST/GMT |
| 静态 | CHA50、HK50（中国/港，不观测 DST） | — |
| 静态 | BTC/ETH/LTC/DOGE/SOL（24/7） | — |

#### 时间值对照（单位：分钟，GMT+8）

| 组 | 模式 | mon_open | break_close | sat_close |
|----|------|----------|-------------|-----------|
| A (外汇/指数) | 夏令 EDT | 360 (6:00) | 295 (4:55) | 295 |
| A (外汇/指数) | 冬令 EST | 420 (7:00) | 355 (5:55) | 355 |
| B (XAU/XAG) | 夏令 EDT | 360 (6:00) | 300 (5:00) | 300 |
| B (XAU/XAG) | 冬令 EST | 420 (7:00) | 360 (6:00) | 360 |
| C GER30 | 夏令 CEST | 390 (6:30) | 180 (3:00) | 180 |
| C GER30 | 冬令 CET | 450 (7:30) | 240 (4:00) | 240 |
| C UKOIL | 夏令 BST | 435 (7:15) | 235 (3:55) | 235 |
| C UKOIL | 冬令 GMT | 495 (8:15) | 295 (4:55) | 295 |

#### 切换日历

> ⚠️ **美国与欧洲/英国 DST 切换日期不同，需分两次执行！**

| 日期 | 操作 | 变量 |
|------|------|------|
| 2026-10-25 | 欧洲/英国切冬令 | `SET @eu_dst_mode = 'winter'` |
| 2026-11-01 | 美国切冬令 | `SET @dst_mode = 'winter'` |
| 2027-03-14 | 美国切夏令 | `SET @dst_mode = 'summer'` |
| 2027-03-28 | 欧洲/英国切夏令 | `SET @eu_dst_mode = 'summer'` |

#### 执行步骤

**1. 编辑脚本，在文件开头设置当前模式**：

```sql
-- deploy/sql/forex_trading_hours_dst_fix.sql
SET @dst_mode = 'summer';       -- 美国：'summer'(EDT) 或 'winter'(EST)
SET @eu_dst_mode = 'summer';    -- 欧洲/英国：'summer'(CEST/BST) 或 'winter'(CET/GMT)
```

**2. 执行脚本**：

```bash
docker exec -i vts-mysql mysql -uroot -proot bladex \
  < deploy/sql/forex_trading_hours_dst_fix.sql
```

**3. 清除 Redis 行情缓存并重启 trade-core**（必须，否则旧值继续生效）：

```bash
# 清除行情符号配置缓存
docker exec vts-redis redis-cli -a blade DEL \
  "market:symbol:conf" "trade:group-symbol:conf"

# 重启 trade-core，触发 InitRedisConfig 重新从 DB 读取并填充 market:symbol:conf
# ⚠️ 若省略此步，market:symbol:conf 缺失会导致所有品种行情停止推送到前端！
docker restart trade-core
```

> **为什么需要重启 trade-core？**  
> `market:symbol:conf` 中的 `tradeTimeConf` 存储每个品种的逐日价格时段（如 `{start:295, end:1440}`），  
> 由 `trade-core` 的 `InitRedisConfig` 启动时从 DB 读入并写入 Redis。  
> 删除该 key 后，若不重启 trade-core，`trade-market` 的 `priceTimeOnOffMap` 将为空，  
> 导致所有品种判断为「休市」，行情数据不再推送到 WebSocket 前端。

---

## OneZero FIX 本地代理

通过 EC2 跳板机将 OneZero FIX 端口转发到本地。

### 跳板机

| 项目 | 值 |
|------|------|
| 地址 | `ec2-user@13.215.120.134` |
| 密钥 | `~/.ssh/id_ed25519_vts` |
| 目标 | `147.160.254.6` |

### 启动端口转发

```bash
# 测试连接
ssh -o ConnectTimeout=8 -o StrictHostKeyChecking=no -i ~/.ssh/id_ed25519_vts ec2-user@13.215.120.134 "echo ok"

# 重建隧道（先杀旧进程，再启动 10319 + 10320）
pkill -f "ssh.*10320:147.160.254.6:10320.*13.215.120.134" || true
pkill -f "ssh.*10319:147.160.254.6:10319.*13.215.120.134" || true

ssh -N -f -i ~/.ssh/id_ed25519_vts \
  -o ExitOnForwardFailure=yes \
  -o ServerAliveInterval=30 \
  -o ServerAliveCountMax=3 \
  -o StrictHostKeyChecking=no \
  -L 10320:147.160.254.6:10320 \
  ec2-user@13.215.120.134 && \
ssh -N -f -i ~/.ssh/id_ed25519_vts \
  -o ExitOnForwardFailure=yes \
  -o ServerAliveInterval=30 \
  -o ServerAliveCountMax=3 \
  -o StrictHostKeyChecking=no \
  -L 10319:147.160.254.6:10319 \
  ec2-user@13.215.120.134 && \
echo "tunnels started"

# 本地验活
lsof -nP -iTCP:10319 -sTCP:LISTEN
lsof -nP -iTCP:10320 -sTCP:LISTEN
nc -zvw2 127.0.0.1 10319
nc -zvw2 127.0.0.1 10320
```

### 端口说明

| 本地端口 | 远端地址 | 说明 |
|---------|---------|------|
| `10320` | `147.160.254.6:10320` | OneZero FIX Trade |
| `10319` | `147.160.254.6:10319` | OneZero FIX Quote |

### ⚠️ 重要：同一 CompID Pair 不允许并发连接

**OZ FIX 协议规定：同一个 `SenderCompID → TargetCompID` pair 在同一时刻只允许一个并发连接。**

- 若已有一个客户端以 `Decode_UAT_Q → Onezero_UAT_Q` 登录，再发起第二个相同 CompID 的 Logon，LP 会**立即关闭新连接（END_OF_STREAM），不返回任何 Logout 消息**。
- Trade 通道（`Decode_UAT_T → Onezero_UAT_T`）同理。

**典型排查场景**：

| 现象 | 可能原因 |
|------|---------|
| Quote 会话发出 Logon 后即 END_OF_STREAM，Trade 正常 | 另一套服务（如 bifu pushgw/orion）已占用 `Decode_UAT_Q` 会话 |
| 两个会话都反复 END_OF_STREAM | 快速重连循环触发 LP 侧保护，需等待一段时间再重试 |

**排查命令**（通过跳板机查看 LP 侧活跃连接）：

```bash
ssh -i ~/.ssh/id_ed25519_vts ec2-user@13.215.120.134 \
  "netstat -tn 2>/dev/null | grep -E '10319|10320'"
# ESTABLISHED = 有其他客户端正在占用该通道
# TIME_WAIT   = 最近断开，LP 尚未完全释放连接
```

**解决方案**：

1. **停止已连接的其他服务**，再启动本服务。
2. **申请第二套 UAT CompID**（如 `Decode_UAT_Q2 / Onezero_UAT_Q2`），VTS 与 go 各用一套。
3. **统一由单一服务接入 LP**，其他服务通过内部接口消费行情/报单。

---

最后更新: 2026年4月15日
