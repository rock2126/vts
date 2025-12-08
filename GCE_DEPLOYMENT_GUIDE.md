# Stellux 项目分析与 GCE 部署方案

## 📊 项目结构分析

### 1. 核心框架层
- **bladex-framework**: 基础框架（42个模块）
  - 提供基础组件、安全、缓存、数据库等支撑

### 2. Blade 平台服务（12个微服务）

| 服务名 | 端口 | 功能 | 部署优先级 |
|--------|------|------|-----------|
| **blade-gateway** | 8000 | API网关 | ⭐⭐⭐⭐⭐ 必需 |
| **blade-auth** | 8100 | 认证服务 | ⭐⭐⭐⭐⭐ 必需 |
| **blade-admin** | 7002 | 后台管理 | ⭐⭐⭐⭐ 重要 |
| **blade-system** | 8010 | 系统管理 | ⭐⭐⭐⭐ 重要 |
| blade-resource | 8012 | 资源管理 | ⭐⭐⭐ 常规 |
| blade-log | 8013 | 日志服务 | ⭐⭐⭐ 常规 |
| blade-develop | 8014 | 开发工具 | ⭐⭐ 可选 |
| blade-swagger | 8015 | API文档 | ⭐⭐ 可选 |
| blade-message | 8016 | 消息服务 | ⭐⭐⭐ 常规 |
| blade-email | 8017 | 邮件服务 | ⭐⭐ 可选 |
| blade-license | 8018 | 许可管理 | ⭐⭐ 可选 |
| blade-license-admin | 8019 | 许可管理后台 | ⭐⭐ 可选 |

### 3. Trade 交易核心服务（10个微服务）

| 服务名 | 端口 | 功能 | 部署优先级 |
|--------|------|------|-----------|
| **trade-core** | 9001 | 交易核心 | ⭐⭐⭐⭐⭐ 必需 |
| **trade-market** | 9002 | 行情服务 | ⭐⭐⭐⭐⭐ 必需 |
| **trade-websocket** | 9003 | WebSocket推送 | ⭐⭐⭐⭐⭐ 必需 |
| **trade-payment** | 9004 | 支付服务 | ⭐⭐⭐⭐ 重要 |
| **trade-agent** | 9005 | 代理商服务 | ⭐⭐⭐⭐ 重要 |
| **trade-crm** | 9006 | 客户关系管理 | ⭐⭐⭐⭐ 重要 |
| trade-follow | 9007 | 跟单服务 | ⭐⭐⭐ 常规 |
| trade-operation | 9008 | 运营服务 | ⭐⭐⭐ 常规 |
| trade-listener | 9009 | 监听服务 | ⭐⭐⭐ 常规 |
| trade-activity | 9010 | 活动服务 | ⭐⭐ 可选 |

### 4. 前端应用（3个）

| 应用名 | 技术栈 | 功能 |
|--------|--------|------|
| **stellux_manager** | React/Ant Design Pro | 管理后台 |
| **subject_client** | React/UmiJS | 用户客户端 |
| **agent-client** | React | 代理商客户端 |

### 5. 区块链合约
- **mullet-contracts**: Solana智能合约（2个项目）
  - mars-betta-trade-dapp
  - mxlp-swap

### 6. 基础依赖服务

| 服务 | 版本 | 用途 |
|------|------|------|
| Nacos | 2.x+ | 服务注册与配置中心 |
| MySQL | 8.0 | 主数据库 |
| Redis | 7.x | 缓存 |
| RabbitMQ | 3.8+ | 消息队列（可选） |

---

## 🎯 GCE 部署方案

### 方案一：单机 All-in-One（推荐起步 - 完整部署）

**机器配置：**
- 机型: **e2-standard-16 (16 vCPU, 64GB RAM)**
- 磁盘: 200GB SSD
- 区域: asia-east1 (台湾) 或 asia-northeast1 (东京)

**部署架构：**
```
┌─────────────────────────────────────────────────┐
│         GCE VM Instance (16C64GB)               │
│  ┌───────────────────────────────────────────┐  │
│  │   Docker Compose - 完整服务栈             │  │
│  │                                           │  │
│  │  基础服务层 (~16GB)                       │  │
│  │  - Nacos (2GB)                           │  │
│  │  - MySQL (8GB)                           │  │
│  │  - Redis (4GB)                           │  │
│  │  - RabbitMQ (2GB)                        │  │
│  │                                           │  │
│  │  Blade服务集群 (~20GB)                    │  │
│  │  - blade-gateway (2GB)                   │  │
│  │  - blade-auth (1.5GB)                    │  │
│  │  - blade-admin (1.5GB)                   │  │
│  │  - blade-system (1.5GB)                  │  │
│  │  - blade-resource (1.5GB)                │  │
│  │  - blade-log (1.5GB)                     │  │
│  │  - blade-develop (1.5GB)                 │  │
│  │  - blade-swagger (1GB)                   │  │
│  │  - blade-message (1.5GB)                 │  │
│  │  - blade-email (1GB)                     │  │
│  │  - blade-license (1GB)                   │  │
│  │  - blade-license-admin (1GB)            │  │
│  │                                           │  │
│  │  Trade服务集群 (~18GB)                    │  │
│  │  - trade-core (2GB)                      │  │
│  │  - trade-market (2GB)                    │  │
│  │  - trade-websocket (2GB)                 │  │
│  │  - trade-payment (1.5GB)                 │  │
│  │  - trade-agent (1.5GB)                   │  │
│  │  - trade-crm (1.5GB)                     │  │
│  │  - trade-follow (2GB)                    │  │
│  │  - trade-operation (1.5GB)               │  │
│  │  - trade-listener (1.5GB)                │  │
│  │  - trade-activity (1.5GB)                │  │
│  │                                           │  │
│  │  前端服务 (~2GB)                          │  │
│  │  - Nginx (stellux_manager)              │  │
│  │  - Nginx (subject_client)               │  │
│  │  - Nginx (agent-client)                 │  │
│  │                                           │  │
│  │  总内存: ~56GB (预留8GB系统)              │  │
│  └───────────────────────────────────────────┘  │
└─────────────────────────────────────────────────┘
```

**完整服务清单（22个微服务 + 4个基础服务）：**

**基础服务(4):**
1. Nacos (服务注册中心)
2. MySQL (数据库)
3. Redis (缓存)
4. RabbitMQ (消息队列)

**Blade服务(12):**
1. blade-gateway (API网关)
2. blade-auth (认证授权)
3. blade-admin (后台管理)
4. blade-system (系统管理)
5. blade-resource (资源管理)
6. blade-log (日志服务)
7. blade-develop (开发工具)
8. blade-swagger (API文档)
9. blade-message (站内消息)
10. blade-email (邮件服务)
11. blade-license (许可证管理)
12. blade-license-admin (许可证后台)

**Trade服务(10):**
1. trade-core (交易核心)
2. trade-market (行情服务)
3. trade-websocket (实时推送)
4. trade-payment (支付服务)
5. trade-agent (代理服务)
6. trade-crm (客户管理)
7. trade-follow (跟单服务)
8. trade-operation (运营服务)
9. trade-listener (事件监听)
10. trade-activity (活动服务)

**前端应用(3):**
1. stellux_manager (管理后台)
2. subject_client (用户客户端)
3. agent-client (代理商客户端)

**预估成本：** ~$280-320/月

**适用场景：**
- ✅ 完整功能生产部署
- ✅ 中小规模用户（日活1000-5000）
- ✅ 单点维护，运维简单
- ⚠️  无高可用保障
- ⚠️  需要定期备份

---

### 方案二：分层部署（生产环境推荐）

**架构设计：**

#### 1. 基础服务层（1台）
- **机型**: e2-standard-2 (2 vCPU, 8GB RAM)
- **服务**: Nacos, MySQL, Redis
- **磁盘**: 50GB SSD
```bash
# 基础服务
- Nacos: 8848
- MySQL: 3306
- Redis: 6379
```

#### 2. 网关层（1台）
- **机型**: e2-medium (2 vCPU, 4GB RAM)
- **服务**: blade-gateway, Nginx
- **磁盘**: 20GB SSD
```bash
# 网关服务
- blade-gateway: 8000
- Nginx: 80, 443
```

#### 3. Blade 服务层（1台）
- **机型**: e2-standard-2 (2 vCPU, 8GB RAM)
- **服务**: blade-auth, blade-system, blade-admin, blade-resource
- **磁盘**: 30GB SSD
```bash
# Blade 核心服务
- blade-auth: 8100
- blade-system: 8010
- blade-admin: 7002
- blade-resource: 8012
```

#### 4. Trade 服务层（1-2台）
- **机型**: e2-standard-4 (4 vCPU, 16GB RAM)
- **服务**: trade-core, trade-market, trade-websocket, trade-payment, trade-agent, trade-crm
- **磁盘**: 30GB SSD
```bash
# Trade 核心服务
- trade-core: 9001
- trade-market: 9002
- trade-websocket: 9003
- trade-payment: 9004
- trade-agent: 9005
- trade-crm: 9006
```

**网络拓扑：**
```
Internet
    │
    ▼
┌───────────────────┐
│  Load Balancer    │  (Cloud Load Balancing)
└────────┬──────────┘
         │
    ┌────┴────┐
    ▼         ▼
┌─────────┐ ┌─────────┐
│ Gateway │ │ Gateway │
│  Layer  │ │  Layer  │  (blade-gateway + Nginx)
└────┬────┘ └────┬────┘
     │           │
     └─────┬─────┘
           │
    ┌──────┴──────────┬──────────┐
    ▼                 ▼          ▼
┌─────────┐     ┌─────────┐  ┌─────────┐
│ Blade   │     │ Trade   │  │ Trade   │
│ Services│     │Services1│  │Services2│
└────┬────┘     └────┬────┘  └────┬────┘
     │               │            │
     └───────┬───────┴────────────┘
             │
        ┌────┴────┐
        │  Base   │
        │ Services│  (Nacos, MySQL, Redis)
        └─────────┘
```

**预估成本：** ~$200-250/月

---

### 方案三：高可用集群（大规模生产）

#### 架构特点：
- **多区域部署**: 跨2-3个可用区
- **服务冗余**: 关键服务2-3副本
- **数据库**: Cloud SQL (MySQL)
- **缓存**: Memorystore (Redis)
- **负载均衡**: Cloud Load Balancing
- **监控**: Cloud Monitoring + Logging

#### 核心组件：
1. **Cloud SQL**: 托管MySQL（主从复制）
2. **Memorystore**: 托管Redis（高可用）
3. **GKE**: Kubernetes集群（服务编排）
4. **Cloud Load Balancing**: 全局负载均衡
5. **Cloud Storage**: 静态资源存储

**预估成本：** ~$500-800/月

---

## 🚀 部署步骤（方案一：单机部署）

### Step 1: 创建 GCE 实例

```bash
# 创建VM实例
gcloud compute instances create stellux-server \
    --project=YOUR_PROJECT_ID \
    --zone=asia-east1-b \
    --machine-type=e2-standard-4 \
    --boot-disk-size=100GB \
    --boot-disk-type=pd-ssd \
    --image-family=ubuntu-2204-lts \
    --image-project=ubuntu-os-cloud \
    --tags=http-server,https-server \
    --metadata=startup-script='#!/bin/bash
apt-get update
apt-get install -y docker.io docker-compose git
usermod -aG docker $USER
systemctl enable docker
systemctl start docker
'
```

### Step 2: 配置防火墙规则

```bash
# 允许HTTP/HTTPS
gcloud compute firewall-rules create allow-http \
    --allow tcp:80,tcp:443 \
    --target-tags http-server

# 允许服务端口
gcloud compute firewall-rules create allow-stellux-services \
    --allow tcp:8000-9010 \
    --target-tags stellux-server
```

### Step 3: 上传代码并编译

```bash
# SSH 到服务器
gcloud compute ssh stellux-server --zone=asia-east1-b

# 克隆代码
git clone https://github.com/jong-un-1/stellux-projects.git
cd stellux-projects

# 安装依赖并编译
make install-deps
make framework
make all
```

### Step 4: 构建 Docker 镜像

```bash
# 使用现有脚本构建镜像
./build-docker-images.sh
```

### Step 5: 配置环境变量

```bash
# 复制环境配置
cp .env.example .env.gce

# 编辑配置
vim .env.gce
```

需要配置的关键变量：
```bash
GCP_PROJECT_ID=your-project-id
GAR_LOCATION=asia-east1
MYSQL_ROOT_PASSWORD=your-strong-password
REDIS_PASSWORD=your-redis-password
NACOS_PASSWORD=your-nacos-password
```

### Step 6: 启动服务

```bash
# 使用 docker-compose 启动
docker-compose -f docker-compose.gce.yml --env-file .env.gce up -d

# 查看服务状态
docker-compose -f docker-compose.gce.yml ps

# 查看日志
docker-compose -f docker-compose.gce.yml logs -f
```

### Step 7: 初始化数据库

```bash
# 进入MySQL容器
docker exec -it stellux-mysql mysql -uroot -p

# 导入初始化脚本
mysql> source /opt/sql/init.sql
```

### Step 8: 配置 Nacos

访问: http://YOUR_VM_IP:8848/nacos
- 默认账号: nacos/nacos
- 创建命名空间: stellux-prod
- 导入配置文件

### Step 9: 验证部署

```bash
# 检查网关
curl http://YOUR_VM_IP:8000/health

# 检查 Nacos 服务注册
curl http://YOUR_VM_IP:8848/nacos/v1/ns/instance/list?serviceName=blade-gateway
```

---

## 📈 监控与维护

### 1. 健康检查脚本

```bash
#!/bin/bash
# health-check.sh

services=(
  "blade-gateway:8000"
  "blade-auth:8100"
  "trade-core:9001"
  "trade-market:9002"
  "trade-websocket:9003"
)

for service in "${services[@]}"; do
  name="${service%%:*}"
  port="${service##*:}"
  
  if curl -sf http://localhost:$port/health > /dev/null; then
    echo "✓ $name is healthy"
  else
    echo "✗ $name is down"
  fi
done
```

### 2. 日志管理

```bash
# 查看指定服务日志
docker-compose -f docker-compose.gce.yml logs -f trade-core

# 清理旧日志
find /opt/stellux/logs -name "*.log" -mtime +7 -delete
```

### 3. 备份策略

```bash
# MySQL 备份
docker exec stellux-mysql mysqldump -uroot -p --all-databases > backup_$(date +%Y%m%d).sql

# Redis 备份
docker exec stellux-redis redis-cli -a blade --rdb /data/dump.rdb
```

---

## 🔧 优化建议

### 1. 性能优化
- 使用 Premium Network Tier
- 启用 gVNIC 网络接口
- 配置 SSD 持久化磁盘
- 调整 JVM 参数：`-Xms2g -Xmx4g`

### 2. 成本优化
- 使用 Preemptible VMs（非生产）
- Reserved Capacity（长期运行）
- 启用 Autoscaling
- 使用 Cloud Storage 存储日志

### 3. 安全加固
- 配置 VPC 私有网络
- 启用 Cloud Armor（WAF）
- 配置 SSL/TLS 证书
- 定期更新系统补丁
- 启用 Cloud IAM 精细权限控制

---

## 📝 关键配置文件

### 1. docker-compose.gce.yml
已存在，包含所有服务配置

### 2. Makefile
已存在，包含编译和依赖安装

### 3. .env.gce
需要创建，配置GCE特定环境变量

---

## 🎯 推荐部署策略

### 阶段一：MVP 最小化部署（6个核心服务）
**成本**: ~$100/月
**服务**:
- blade-gateway
- blade-auth
- blade-system
- trade-core
- trade-market
- trade-websocket

### 阶段二：完整功能（12个服务）
**成本**: ~$200/月
**新增服务**:
- blade-admin, blade-resource, blade-log
- trade-payment, trade-agent, trade-crm

### 阶段三：高可用集群
**成本**: ~$500/月
**架构升级**:
- 多实例部署
- 负载均衡
- 云原生数据库

---

## 📞 技术支持

- GitHub: https://github.com/jong-un-1/stellux-projects
- Docker Hub: （待配置）
- 文档: 查看 `DEPLOYMENT_GUIDE.md`

---

生成时间: 2025-12-08
