# VTS

基于 **BladeX-Tool 4.7.0** 框架构建的金融交易平台，采用 Spring Cloud 微服务架构。

## 技术栈

| 技术 | 版本 |
|------|------|
| 框架 | BladeX-Tool 4.7.0 (Spring Cloud) |
| Java | JDK 17 |
| Spring Boot | 3.5.6 |
| 构建工具 | Maven 3.8.1+ |
| 数据库 | MySQL 8.0+ |
| 缓存 | Redis 7.0+ |
| 消息队列 | RabbitMQ 3.8+ |
| 服务注册 | Nacos 2.x+ |
| 容器化 | Docker |

## 模块结构

```
vts-projects/
├── bladex-framework/        # 基础框架（4.7.0.RELEASE）
├── blade-common/            # 通用工具和基础组件
├── blade-service/           # Blade 平台服务集群
│   ├── blade-gateway        # API 网关（8000）
│   ├── blade-auth           # 认证授权（8100）
│   ├── blade-system         # 系统管理（8010）
│   ├── blade-admin          # 后台管理（7002）
│   ├── blade-resource       # 资源管理（8012）
│   ├── blade-log            # 日志服务（8030）
│   ├── blade-message        # 消息服务（8040）
│   ├── blade-email          # 邮件服务（8060）
│   ├── blade-swagger        # API 文档（8050）
│   ├── blade-develop        # 代码生成器（8020）
│   └── blade-license        # 许可证管理
├── blade-service-api/       # Blade 服务 API 定义
├── trade-service/           # 交易业务服务集群
│   ├── trade-core           # 交易核心（9001）
│   ├── trade-market         # 行情服务（9002）
│   ├── trade-websocket      # WebSocket 实时推送（9003）
│   ├── trade-payment        # 支付服务（9004）
│   ├── trade-agent          # 代理商服务（9005）
│   ├── trade-crm            # crm管理（9006）
│   ├── trade-social         # 社交交易/跟单服务（9007）
│   ├── trade-operation      # 运营服务（9008）
│   ├── trade-listener       # 事件监听（9009）
│   └── trade-activity       # 活动服务（9010）
├── trade-service-api/       # 交易服务 API 定义
├── trade-quote-adapter/    # 行情源适配器（MT5/PrimeXM/OneZero）
├── vts-agent-client/        # 代理商前端
├── vts-crm-manager/         # 管理后台前端
└── vts-client/              # 用户客户端前端
```

## 快速开始

### 环境要求

- JDK 17
- Maven 3.8.1+
- Docker（可选，用于容器化部署）

### 1. 编译所有项目

> ⚠️ 各模块存在依赖关系，必须按顺序完整编译。

```bash
# 一键完整编译（推荐）
make all

# 快速编译（并行，跳过测试和文档）
make quick
```

编译顺序（`make all` 自动处理）：
```
1. bladex-framework  →  2. blade-common  →  3. blade-service-api
→  4. trade-service-api  →  5. trade-quote-adapter
→  6. blade-service  →  7. trade-service
```

### 2. 启动基础设施

```bash
# 启动 Nacos、MySQL、Redis、RabbitMQ
docker compose -f deploy/docker-compose/docker-compose_dev.yml up -d
```

### 3. 启动服务

推荐启动顺序：

1. `blade-auth` — 认证服务
2. `blade-gateway` — API 网关
3. `blade-system` — 系统服务
4. `trade-core`、`trade-market` — 交易核心服务

```bash
java -jar blade-service/blade-gateway/target/blade-gateway.jar \
  --spring.cloud.nacos.config.server-addr=127.0.0.1:8848 \
  --spring.profiles.active=dev
```

## 常用 Make 命令

```bash
make all              # 完整编译所有模块
make quick            # 快速并行编译
make compile-ordered  # 按顺序逐步编译（排查问题用）
make framework        # 仅编译框架
make clean            # 清理编译产物
make clean-all        # 深度清理
make docker-build     # 构建所有 Docker 镜像
make list-jars        # 列出所有生成的 JAR
make help             # 查看完整命令列表
```

运行后端回归使用 `make test`。需要运行数据库和缓存集成用例时，使用 `make test-integration`。该目标与 CI 共用测试脚本，通过 Docker 创建临时 MySQL 和两套 Redis，载入仓库表结构，结束时清理容器。邮件与 RabbitMQ 投递集成用例会实际调用配置的服务，仅在准备好对应测试环境后通过 `-Dvts.delivery.integration=true` 单独启用。

## 文档

| 文档 | 说明 |
|------|------|
| [部署指南](docs/README.md) | 部署指南（Docker / JAR / systemd） |

## 服务端口一览

| 服务 | 端口 |
|------|------|
| blade-gateway | 8000 |
| blade-auth | 8100 |
| blade-system | 8010 |
| blade-admin | 7002 |
| trade-core | 9001 |
| trade-market | 9002 |
| trade-websocket | 9003 |
| trade-payment | 9004 |
| trade-agent | 9005 |
| trade-crm | 9006 |
| Nacos | 8848 |
| MySQL | 3306 |
| Redis | 6379 |

## 许可证与版权声明

VTS 采用 [MIT + NO CLAUDE License (MITNC-1.0)](LICENSE)，标识为 `LicenseRef-MITNC-1.0`。该许可仅适用于 rock2126 有权授权的原创代码和文档。

BladeX、Portexa、wangEditor、TradingView 等第三方组件及行情数据沿用各自的授权条款，详见 [NOTICE](NOTICE)。

---

最后更新于 2026 年 12 月 22 日
