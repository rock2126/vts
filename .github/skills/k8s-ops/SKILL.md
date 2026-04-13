---
name: k8s-ops
description: "VTS 本地运维操作（Docker Compose）。Use when: 启动/停止本地开发环境、查看服务日志、排查 Docker Compose 问题、管理 Nacos 配置、构建和推送 Docker 镜像。触发词: docker, compose, nacos, deploy, logs, 部署, 日志, 重启, 镜像构建, 本地环境"
---

# VTS 本地运维操作

## Docker Compose 基础设施

配置目录：`deploy/docker-compose/`
环境文件：`deploy/docker-compose/.env.dev`（开发）/ `.env.test`（测试）/ `.env.prod`（生产）

```bash
# 启动开发环境（Nacos + MySQL + Redis）
docker compose --env-file deploy/docker-compose/.env.dev -f deploy/docker-compose/docker-compose_dev.yml up -d

# 停止
docker compose --env-file deploy/docker-compose/.env.dev -f deploy/docker-compose/docker-compose_dev.yml down

# 查看状态
docker compose --env-file deploy/docker-compose/.env.dev -f deploy/docker-compose/docker-compose_dev.yml ps

# 查看特定服务日志
docker compose --env-file deploy/docker-compose/.env.dev -f deploy/docker-compose/docker-compose_dev.yml logs -f blade-gateway

# 重启某个服务
docker compose --env-file deploy/docker-compose/.env.dev -f deploy/docker-compose/docker-compose_dev.yml restart blade-auth
```

---

## 常用服务地址

| 服务 | 地址 | 说明 |
|------|------|------|
| Nacos | http://localhost:8848/nacos | 账号: nacos/nacos |
| MySQL | localhost:3306 | root/root，库: bladex |
| Redis | localhost:6379 | 密码: blade |
| blade-gateway | http://localhost:8000 | API 入口 |
| blade-admin | http://localhost:7002 | Spring Boot Admin |
| blade-auth | http://localhost:8100 | 认证服务 |

---

## Docker 镜像构建 & 推送

```bash
# 构建所有服务镜像（namespace=vts）
make docker-build

# 构建单个服务
mvn clean package -pl blade-service/blade-gateway -am -DskipTests
docker build -t vts/blade-gateway:4.7.0.RELEASE blade-service/blade-gateway/

# 推送镜像
make docker-push
```

镜像命名格式：`vts/{service}:4.7.0.RELEASE`

---

## Nacos 配置管理

Nacos Namespace：
- 本地开发: `vts-dev`
- 生产: `vts-prod`

```bash
# 通过 API 查看配置
curl "http://localhost:8848/nacos/v1/cs/configs?dataId={service}.yaml&group=DEFAULT_GROUP&tenant=vts-dev"
```

---

## 排查启动失败

### 服务无法连接 Nacos
```bash
# 检查 Nacos 是否正常
curl http://localhost:8848/nacos/actuator/health

# 检查 Docker 网络
docker network inspect docker-compose_vts_dev_net 2>/dev/null || docker network ls | grep vts
```

### MySQL 连接失败
```bash
# 检查 MySQL 是否启动
docker ps | grep mysql

# 查看 MySQL 日志
docker logs vts-mysql --tail=50
```

### 编译后服务不更新
```bash
# 重新构建并重启
make docker-build
docker compose --env-file deploy/docker-compose/.env.dev -f deploy/docker-compose/docker-compose_dev.yml up -d --force-recreate blade-gateway
```

---

## 编译构建速查

```bash
make all            # 完整编译（framework + 所有业务模块）
make framework      # 只编译 bladex-framework
make blade-services # 只编译 blade-service/* 模块
make trade-services # 只编译 trade-service/* 模块
make gateway        # 单服务：blade-gateway
make trade-payment  # 单服务：trade-payment
make docker-build   # 构建所有 Docker 镜像
```
