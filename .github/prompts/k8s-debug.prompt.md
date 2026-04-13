---
description: "诊断 VTS Docker Compose 服务启动失败或运行异常。提供服务名，自动排查容器状态、日志、Nacos 配置。"
argument-hint: "服务名 (e.g. blade-gateway, trade-payment, blade-auth)"
agent: "agent"
tools: [execute, read, search]
---

对指定 VTS 服务进行系统性故障诊断。

## 输入

服务名（若未提供则询问）：`$SERVICE`

## 诊断步骤（按序执行，发现问题立即报告）

### Step 1 — 容器基本状态
```bash
docker ps | grep $SERVICE
docker compose --env-file deploy/docker-compose/.env.dev -f deploy/docker-compose/docker-compose_dev.yml ps $SERVICE
```
检查：STATE（Up/Exit/Restarting）、运行时长。

### Step 2 — 查看容器日志
```bash
docker compose --env-file deploy/docker-compose/.env.dev -f deploy/docker-compose/docker-compose_dev.yml logs --tail=100 $SERVICE
```
重点识别：
- `Connection refused` → 依赖服务（Nacos/MySQL/Redis）未就绪
- `Unable to connect to Nacos` → Nacos 未启动或 namespace 配置错误
- `Access denied for user 'root'@` → MySQL 密码或权限问题
- `ClassNotFoundException` / `NoSuchMethodError` → 编译后未重新构建镜像
- `Port already in use` → 端口冲突

### Step 3 — 基础设施检查
```bash
# Nacos
curl -s http://localhost:8848/nacos/actuator/health

# MySQL
docker ps | grep mysql
docker logs vts-mysql --tail=20

# Redis
docker ps | grep redis
docker exec -it vts-redis redis-cli -a blade ping
```

### Step 4 — Nacos 配置检查
```bash
# 查看服务是否在 Nacos 注册成功
curl -s "http://localhost:8848/nacos/v1/ns/instance/list?serviceName=$SERVICE&namespaceId=vts-dev"
```
- 若 hosts 为空 → 服务未注册，可能启动失败

### Step 5 — 镜像版本检查
```bash
docker images | grep $SERVICE
```
若镜像旧于代码修改时间，需重新构建：
```bash
make trade-$SERVICE   # 或 make $SERVICE
make docker-build
docker compose --env-file deploy/docker-compose/.env.dev -f deploy/docker-compose/docker-compose_dev.yml up -d --force-recreate $SERVICE
```

## 诊断结论格式

```
服务: {SERVICE}
状态: {Running/Stopped/Restarting}
根因: {一句话描述}
修复步骤:
1. ...
2. ...
```
