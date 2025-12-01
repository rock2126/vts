# 环境变量配置指南

## 配置方式

### 1️⃣ 本地开发 (macOS/Linux)

#### 方式一：在 shell 配置文件中设置

编辑 `~/.zshrc` 或 `~/.bashrc`：

```bash
# 编辑配置文件
vim ~/.zshrc

# 添加以下内容
export TENCENT_SECRET_ID="your-actual-secret-id"
export TENCENT_SECRET_KEY="your-actual-secret-key"

# 重新加载配置
source ~/.zshrc
```

#### 方式二：使用 .env 文件（推荐）

```bash
# 1. 复制示例文件
cp .env.example .env

# 2. 编辑 .env 文件，填入真实的密钥
vim .env

# 3. 在启动应用前加载环境变量
source .env
```

#### 方式三：临时设置（仅当前会话有效）

```bash
export TENCENT_SECRET_ID="your-actual-secret-id"
export TENCENT_SECRET_KEY="your-actual-secret-key"

# 运行应用
mvn spring-boot:run
```

---

### 2️⃣ IDEA/IntelliJ 配置

1. 打开 Run/Debug Configurations
2. 选择你的 Spring Boot 应用配置
3. 在 **Environment variables** 中添加：
   ```
   TENCENT_SECRET_ID=your-actual-secret-id;TENCENT_SECRET_KEY=your-actual-secret-key
   ```

---

### 3️⃣ VS Code 配置

编辑 `.vscode/launch.json`，在相应的配置中添加 `env` 字段：

```json
{
  "type": "java",
  "name": "Debug Trade-Core",
  "request": "launch",
  "mainClass": "org.trade.core.CoreApplication",
  "env": {
    "TENCENT_SECRET_ID": "your-actual-secret-id",
    "TENCENT_SECRET_KEY": "your-actual-secret-key"
  }
}
```

---

### 4️⃣ Docker 部署

#### 方式一：在 docker-compose.yml 中设置

```yaml
services:
  trade-core:
    image: stellux/trade-core:latest
    environment:
      - TENCENT_SECRET_ID=your-actual-secret-id
      - TENCENT_SECRET_KEY=your-actual-secret-key
      - SPRING_PROFILES_ACTIVE=prod
```

#### 方式二：使用 .env 文件

创建 `.env` 文件：
```bash
TENCENT_SECRET_ID=your-actual-secret-id
TENCENT_SECRET_KEY=your-actual-secret-key
```

在 `docker-compose.yml` 中引用：
```yaml
services:
  trade-core:
    image: stellux/trade-core:latest
    env_file:
      - .env
```

#### 方式三：Docker run 命令

```bash
docker run -d \
  -e TENCENT_SECRET_ID=your-actual-secret-id \
  -e TENCENT_SECRET_KEY=your-actual-secret-key \
  stellux/trade-core:latest
```

---

### 5️⃣ Kubernetes 部署

#### 使用 Secret

```bash
# 创建 Secret
kubectl create secret generic tencent-credentials \
  --from-literal=secret-id=your-actual-secret-id \
  --from-literal=secret-key=your-actual-secret-key
```

在 Deployment 中引用：

```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: trade-core
spec:
  template:
    spec:
      containers:
      - name: trade-core
        image: stellux/trade-core:latest
        env:
        - name: TENCENT_SECRET_ID
          valueFrom:
            secretKeyRef:
              name: tencent-credentials
              key: secret-id
        - name: TENCENT_SECRET_KEY
          valueFrom:
            secretKeyRef:
              name: tencent-credentials
              key: secret-key
```

---

### 6️⃣ 生产环境服务器

#### 方式一：系统环境变量

```bash
# 编辑系统环境变量
sudo vim /etc/environment

# 添加：
TENCENT_SECRET_ID="your-actual-secret-id"
TENCENT_SECRET_KEY="your-actual-secret-key"

# 重启服务生效
```

#### 方式二：Systemd 服务配置

如果使用 systemd 管理服务，编辑服务文件：

```bash
sudo vim /etc/systemd/system/stellux-core.service
```

添加环境变量：
```ini
[Service]
Environment="TENCENT_SECRET_ID=your-actual-secret-id"
Environment="TENCENT_SECRET_KEY=your-actual-secret-key"
ExecStart=/usr/bin/java -jar /opt/stellux/trade-core.jar
```

重新加载并重启：
```bash
sudo systemctl daemon-reload
sudo systemctl restart stellux-core
```

---

### 7️⃣ Jenkins CI/CD

在 Jenkins Pipeline 中：

```groovy
pipeline {
    agent any
    environment {
        TENCENT_SECRET_ID = credentials('tencent-secret-id')
        TENCENT_SECRET_KEY = credentials('tencent-secret-key')
    }
    stages {
        stage('Build') {
            steps {
                sh 'mvn clean package'
            }
        }
    }
}
```

---

## 验证环境变量

### Java 代码中验证

```bash
# 运行应用后，可以在日志中看到是否正确读取
java -jar your-app.jar

# 或者添加启动参数查看
java -Dlogging.level.root=DEBUG -jar your-app.jar
```

### 命令行验证

```bash
# 查看环境变量是否设置
echo $TENCENT_SECRET_ID
echo $TENCENT_SECRET_KEY

# 在应用中验证
mvn spring-boot:run -Dspring-boot.run.jvmArguments="-Dlogging.level.org.springblade=DEBUG"
```

---

## 安全建议

⚠️ **重要提醒：**

1. ❌ **永远不要**将 `.env` 文件提交到 Git 仓库
2. ✅ 已在 `.gitignore` 中排除 `.env` 文件
3. ✅ 使用密钥管理服务（如 AWS Secrets Manager、HashiCorp Vault）存储敏感信息
4. ✅ 定期轮换密钥
5. ✅ 为不同环境使用不同的密钥（dev/test/prod）
6. ✅ 限制密钥的访问权限

---

## 当前项目中使用环境变量的位置

1. **Java 文件**:
   - `blade-service/blade-email/.../MailSendUtil.java`
   - `blade-service/blade-email/.../SendEmailQueueHandler.java`
   
2. **配置文件**:
   - `trade-service/trade-crm/src/main/resources/application-dev.yml`
   - `trade-service/trade-crm/src/main/resources/application-test.yml`
   - `trade-service/trade-crm/src/main/resources/application-prod.yml`

配置格式：
```yaml
tencent:
  faceid:
    secretId: ${TENCENT_SECRET_ID:your-secret-id}
    secretKey: ${TENCENT_SECRET_KEY:your-secret-key}
```

解释：`${ENV_VAR:default}` 表示优先使用环境变量 `ENV_VAR`，如果不存在则使用默认值 `default`。

---

## 快速开始

```bash
# 1. 复制环境变量模板
cp .env.example .env

# 2. 编辑并填入真实密钥
vim .env

# 3. 加载环境变量
source .env

# 4. 启动应用
mvn spring-boot:run
```
