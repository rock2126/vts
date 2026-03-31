# Stellux

基于 **BladeX 3.3.1** 框架构建的金融交易平台，采用 Spring Cloud 微服务架构。

## 技术栈

| 技术 | 版本 |
|------|------|
| 框架 | BladeX 3.3.1 (Spring Cloud) |
| Java | JDK 1.8 |
| Spring Boot | 2.7.18 |
| 构建工具 | Maven 3.8.1+ |
| 数据库 | MySQL 8.0+ |
| 缓存 | Redis 7.0+ |
| 消息队列 | RabbitMQ 3.8+ |
| 服务注册 | Nacos 2.x+ |
| 容器化 | Docker |

## 模块结构

```
stellux-projects/
├── bladex-framework/        # 基础框架（42个模块）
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
│   ├── trade-crm            # 客户关系管理（9006）
│   ├── trade-follow         # 跟单服务（9007）
│   ├── trade-operation      # 运营服务（9008）
│   ├── trade-listener       # 事件监听（9009）
│   └── trade-activity       # 活动服务（9010）
├── trade-service-api/       # 交易服务 API 定义
├── trade-datasource-jar/    # 数据源适配器（Binance/Huobi/MT5/PrimeXM）
├── agent-client/            # 代理商前端
├── stellux_manager/         # 管理后台前端
└── subject_client/          # 用户客户端前端
```

## 快速开始

### 环境要求

- JDK 1.8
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
→  4. trade-service-api  →  5. trade-datasource-jar
→  6. blade-service  →  7. trade-service
```

### 2. 启动基础设施

```bash
# 启动 Nacos、MySQL、Redis、RabbitMQ
docker-compose -f script/docker-compose/docker-compose_dev.yml up -d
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

## 文档

| 文档 | 说明 |
|------|------|
| [DEVELOPMENT.md](DEVELOPMENT.md) | 开发环境配置、构建说明 |
| [DEPLOYMENT_GUIDE.md](DEPLOYMENT_GUIDE.md) | 部署指南（Docker / JAR / systemd） |
| [GCE_DEPLOYMENT_GUIDE.md](GCE_DEPLOYMENT_GUIDE.md) | GCE 云端部署方案 |
| [ENV_SETUP.md](ENV_SETUP.md) | 环境变量配置指南 |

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

## 版权声明

本项目基于 **BladeX** 商业框架开发，BladeX 系列产品知识产权归**上海布雷德科技有限公司**独立所有。使用须遵守 [BladeX 商业授权许可协议](https://license.bladex.cn)。

---

最后更新: 2026年3月31日
