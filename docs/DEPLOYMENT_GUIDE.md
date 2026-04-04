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

4. **RabbitMQ** (消息队列，可选)
   - 版本: 3.8+
   - 端口: 5672, 15672

## 二、部署前置步骤：编译所有项目

> ⚠️ **无论选择哪种部署方式，必须先完整编译所有项目，才能构建镜像或运行 JAR 包。**

### 编译顺序

各模块存在依赖关系，必须按以下顺序编译：

```
1. bladex-framework  ← 基础框架
2. blade-common          ← 通用工具
3. blade-service-api     ← Blade 服务 API
4. trade-service-api     ← 交易服务 API
5. trade-datasource-jar  ← 数据源适配器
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
# 导入开发环境配置（blade.yaml + blade-dev.yaml + blade-gateway-dev.json）
python3 deploy/nacos_import.py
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
  ├─ Nacos (8848)
  ├─ MySQL (3306)
  └─ Redis (6379)
       ↓
核心服务层:
  ├─ blade-gateway (8000) - API 网关
  ├─ blade-auth (8100) - 认证授权
  └─ blade-system (7003) - 系统管理
       ↓
业务服务层:
  ├─ trade-core (9001) - 交易核心
  ├─ trade-market (9002) - 行情服务
  ├─ trade-payment (9003) - 支付服务
  ├─ trade-websocket (9004) - WebSocket
  ├─ trade-crm (9005) - CRM
  ├─ trade-agent (9006) - 代理商
  ├─ trade-operation (9007) - 运营
  └─ trade-social (9007) - 社交交易/跟单
```

**启动顺序**:

1. 基础设施 → 2. 核心服务 → 3. 业务服务

---

## 五、健康检查

### 访问地址

- **API 网关**: <http://localhost:8000>
- **Nacos 控制台**: <http://localhost:8848/nacos>
- **Swagger 文档**: <http://localhost:8000/doc.html>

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

## 十、数据初始化 / 常用运维 SQL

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

### 2. 清除 Redis 租户菜单缓存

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

最后更新: 2026年4月4日
