# Stellux CI/CD 部署指南

## GitHub Actions 自动化部署到 GCE

### 前置要求

1. **Google Cloud Platform 账户**
   - 创建 GCP 项目
   - 启用 Artifact Registry API
   - 创建服务账号并下载密钥

2. **GitHub Secrets 配置**

在 GitHub 仓库设置中配置以下 Secrets：

```
GCP_PROJECT_ID        # GCP项目ID
GCP_SA_KEY           # 服务账号JSON密钥
```

### GCE 实例设置

#### 1. 创建 GCE 实例

```bash
gcloud compute instances create stellux-production \
  --project=YOUR_PROJECT_ID \
  --zone=us-central1-a \
  --machine-type=e2-standard-4 \
  --boot-disk-size=100GB \
  --boot-disk-type=pd-standard \
  --image-family=ubuntu-2204-lts \
  --image-project=ubuntu-os-cloud \
  --scopes=https://www.googleapis.com/auth/cloud-platform
```

#### 2. 配置实例

SSH 登录到实例并运行设置脚本：

```bash
# 上传脚本
gcloud compute scp scripts/gce-setup.sh stellux-production:/tmp/ --zone=us-central1-a

# SSH 登录
gcloud compute ssh stellux-production --zone=us-central1-a

# 运行设置脚本
sudo bash /tmp/gce-setup.sh
```

#### 3. 配置环境变量

编辑 `/opt/stellux/.env`:

```bash
sudo nano /opt/stellux/.env
```

更新以下值：
- `GCP_PROJECT_ID`: 你的 GCP 项目 ID
- `MYSQL_ROOT_PASSWORD`: 设置强密码
- `REDIS_PASSWORD`: 设置强密码

#### 4. 配置 Google Cloud 认证

```bash
gcloud auth login
gcloud auth configure-docker us-central1-docker.pkg.dev
```

#### 5. 复制 docker-compose 配置

```bash
sudo cp docker-compose.gce.yml /opt/stellux/
```

### Artifact Registry 设置

创建 Docker 镜像仓库：

```bash
gcloud artifacts repositories create stellux \
  --repository-format=docker \
  --location=us-central1 \
  --description="Stellux Trading Platform Images"
```

### 工作流程说明

#### 触发条件

- **Push** 到 `main` 或 `develop` 分支
- **Pull Request** 到 `main` 分支
- **手动触发** (workflow_dispatch)

#### 构建流程

1. **构建阶段** (并行)
   - Blade 服务: gateway, admin, auth, log, resource, system, email, message, swagger
   - Trade 服务: core, crm, market, websocket, listener, follow, operation, payment

2. **推送阶段**
   - 构建 Docker 镜像
   - 推送到 Artifact Registry
   - 标记: `latest` 和 `<git-sha>`

3. **部署阶段** (仅 main 分支)
   - SSH 到 GCE 实例
   - 拉取最新镜像
   - 重启服务
   - 清理旧镜像

### 手动部署

#### 在 GCE 实例上

```bash
# 进入部署目录
cd /opt/stellux

# 拉取最新镜像
docker-compose -f docker-compose.gce.yml pull

# 重启服务
docker-compose -f docker-compose.gce.yml up -d --force-recreate

# 查看状态
docker-compose -f docker-compose.gce.yml ps

# 查看日志
docker-compose -f docker-compose.gce.yml logs -f blade-gateway
```

#### 使用 systemd

```bash
# 启动
sudo systemctl start stellux

# 停止
sudo systemctl stop stellux

# 重启
sudo systemctl restart stellux

# 查看状态
sudo systemctl status stellux

# 开机自启
sudo systemctl enable stellux
```

### 监控和维护

#### 查看服务状态

```bash
docker ps --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}"
```

#### 查看日志

```bash
# 实时日志
docker logs -f blade-gateway

# 最近100行
docker logs --tail 100 blade-gateway

# 日志文件位置https://console.cloud.google.com/billing/linkedaccount?project=stellux-platform
ls /opt/stellux/logs/
```

#### 数据库管理

```bash
# 连接MySQL
docker exec -it stellux-mysql mysql -uroot -p

# 备份数据库
docker exec stellux-mysql mysqldump -uroot -p bladex > backup.sql

# 恢复数据库
docker exec -i stellux-mysql mysql -uroot -p bladex < backup.sql
```

#### 清理资源

```bash
# 清理未使用的镜像
docker image prune -f

# 清理未使用的容器
docker container prune -f

# 清理未使用的数据卷
docker volume prune -f
```

### 访问服务

- **API 网关**: http://YOUR_INSTANCE_IP:8000
- **Nacos 控制台**: http://YOUR_INSTANCE_IP:8848/nacos (nacos/nacos)
- **后台管理**: http://YOUR_INSTANCE_IP:7002
- **Swagger 文档**: http://YOUR_INSTANCE_IP:18000

### 防火墙规则

配置 GCE 防火墙规则允许访问：

```bash
gcloud compute firewall-rules create allow-stellux \
  --allow tcp:8000,tcp:8100,tcp:7002,tcp:8848,tcp:6001,tcp:6004 \
  --source-ranges 0.0.0.0/0 \
  --description "Allow Stellux services"
```

### 故障排查

#### 服务无法启动

1. 检查日志：`docker logs <container_name>`
2. 检查配置：`cat /opt/stellux/.env`
3. 检查 Nacos 连接：`docker logs stellux-nacos`
4. 检查数据库连接：`docker logs stellux-mysql`

#### 镜像拉取失败

```bash
# 重新认证
gcloud auth configure-docker us-central1-docker.pkg.dev

# 手动拉取测试
docker pull us-central1-docker.pkg.dev/YOUR_PROJECT/stellux/blade-gateway:latest
```

#### 内存不足

调整 docker-compose.gce.yml 中的内存限制：

```yaml
deploy:
  resources:
    limits:
      memory: 1G
    reservations:
      memory: 512M
```

### 成本优化

1. **使用 Preemptible VM** (开发环境)
2. **调整实例类型** 根据负载选择合适的机型
3. **设置自动关机** 非工作时间自动停机
4. **清理旧镜像** 定期清理 Artifact Registry 中的旧版本

### 安全建议

1. **密码管理**: 使用 Google Secret Manager
2. **网络隔离**: 配置 VPC 和防火墙规则
3. **TLS/SSL**: 配置 HTTPS (使用 nginx 或 Cloud Load Balancer)
4. **监控告警**: 启用 Cloud Monitoring 和 Cloud Logging
5. **定期备份**: 自动化数据库备份

### 支持

遇到问题请检查：
- GitHub Actions 日志
- GCE 实例日志: `/var/log/syslog`
- 应用日志: `/opt/stellux/logs/`
- Docker 日志: `docker logs <container_name>`
