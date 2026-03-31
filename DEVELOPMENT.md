# Stellux 开发环境配置指南

## 项目概述

**Stellux** 是一个基于 **BladeX 3.3.1** 框架的金融交易平台，采用微服务架构。

### 技术栈
- **框架**: BladeX 3.3.1 (基于 Spring Cloud)
- **Java 版本**: JDK 1.8
- **构建工具**: Maven 3.8.1+
- **Spring Boot**: 2.7.18
- **数据库**: MySQL (支持 Oracle/PostgreSQL/DM/SqlServer)
- **容器化**: Docker

## 项目模块结构

### 核心基础模块
- **blade-common**: 通用工具和基础组件
- **blade-service**: 基础服务模块
  - `blade-gateway`: API 网关服务
  - `blade-auth`: 认证授权服务
  - `blade-admin`: 系统管理服务
  - `blade-system`: 系统核心服务
  - `blade-log`: 日志服务
  - `blade-message`: 消息服务
  - `blade-resource`: 资源管理服务
  - `blade-swagger`: API 文档服务
  - `blade-email`: 邮件服务
  - `blade-license`: 许可证服务
  - `blade-develop`: 代码生成器

### 交易业务模块
- **trade-service**: 交易核心业务
  - `trade-core`: 交易核心服务
  - `trade-market`: 行情服务
  - `trade-websocket`: WebSocket 实时推送
  - `trade-listener`: 事件监听服务
  - `trade-crm`: 客户关系管理
  - `trade-follow`: 跟单服务
  - `trade-operation`: 运营服务
  - `trade-payment`: 支付服务
  - `trade-agent`: 代理商服务
  - `trade-activity`: 活动服务

### API 模块
- **blade-service-api**: 基础服务 API
- **trade-service-api**: 交易服务 API

### 数据源适配器
- **trade-datasource-jar**: 交易数据源 JAR
  - Binance 交易所适配器
  - Huobi 交易所适配器
  - MT5 交易平台适配器
  - PrimeXM 交易平台适配器

## 环境配置要求

### 必需环境
1. **JDK 1.8**
   ```bash
   # 检查 Java 版本
   java -version
   
   # macOS 安装 (推荐使用 SDKMAN)
   curl -s "https://get.sdkman.io" | bash
   sdk install java 8.0.392-zulu
   ```

2. **Maven 3.8.1+**
   ```bash
   # 检查 Maven 版本
   mvn -version
   
   # macOS 安装
   brew install maven
   ```

3. **Docker** (可选，用于容器化部署)
   ```bash
   # 检查 Docker 版本
   docker --version
   docker-compose --version
   ```

### 配置文件位置
- Nacos 配置文件: `doc/nacos/`
  - `blade-dev.yaml`: 开发环境
  - `blade-test.yaml`: 测试环境
  - `blade-prod.yaml`: 生产环境

## VS Code 开发环境配置

### 1. 安装推荐扩展

打开 VS Code 后，按下 `Cmd+Shift+P`，输入 `Extensions: Show Recommended Extensions`，安装以下扩展：

#### Java 核心扩展
- **Extension Pack for Java** (vscjava.vscode-java-pack)
- **Language Support for Java** (redhat.java)
- **Debugger for Java** (vscjava.vscode-java-debug)
- **Maven for Java** (vscjava.vscode-maven)

#### Spring Boot 扩展
- **Spring Boot Extension Pack** (vmware.vscode-spring-boot)
- **Spring Boot Dashboard** (vscjava.vscode-spring-boot-dashboard)

#### 其他工具
- **Docker** (ms-azuretools.vscode-docker)
- **GitLab Workflow** (gitlab.gitlab-workflow)
- **XML** (redhat.vscode-xml)
- **YAML** (redhat.vscode-yaml)
- **REST Client** (humao.rest-client) - API 测试

### 2. 配置 Java 路径

编辑 `.vscode/settings.json`，更新 Java 路径：

```json
{
  "java.configuration.runtimes": [
    {
      "name": "JavaSE-1.8",
      "path": "/Library/Java/JavaVirtualMachines/zulu-8.jdk/Contents/Home",
      "default": true
    }
  ],
  "spring-boot.ls.java.home": "/Library/Java/JavaVirtualMachines/zulu-8.jdk/Contents/Home"
}
```

**查找 Java 安装路径**:
```bash
/usr/libexec/java_home -V
```

### 3. 配置 Maven 路径

```json
{
  "maven.executable.path": "/usr/local/bin/mvn"
}
```

**查找 Maven 安装路径**:
```bash
which mvn
```

## 项目构建

> ⚠️ **必须先完整编译所有模块，再启动任何服务。** 各模块之间存在依赖关系，编译顺序不正确会导致编译失败。

### 编译顺序说明

模块间依赖顺序如下：
```
1. bladex-framework      ← 基础框架，最先编译
2. blade-common          ← 通用工具
3. blade-service-api     ← Blade 服务 API 定义
4. trade-service-api     ← 交易服务 API 定义
5. trade-datasource-jar  ← 数据源适配器
6. blade-service         ← Blade 服务集群
7. trade-service         ← 交易服务集群
```

### 推荐方式：使用 Makefile 一键编译

```bash
# 【推荐】完整编译所有模块（含框架）
make all

# 快速编译（并行 -T 4C，跳过测试和文档）
make quick

# 按依赖顺序逐步编译（排查问题用）
make compile-ordered
```

> `make all` 会自动按顺序执行：环境检查 → 编译框架 → 编译所有子模块安装到本地仓库。

### 分步编译

```bash
# 第一步：必须先编译框架
make framework

# 第二步：编译并安装所有子模块
make install

# 或分别编译各模块（顺序不可颠倒）
make blade-common
make blade-service-api
make trade-service-api
make datasource
make blade-services
make trade-services
```

### 仅打包（不安装到本地仓库）

```bash
# 打包（需先确保框架已编译）
make package
```

### 编译单个服务（前提：已完成完整编译）

```bash
# 网关服务
make gateway

# 认证服务
make auth

# 系统服务
make system

# 交易核心
make trade-core

# 或直接进入目录
cd blade-service/blade-gateway
mvn clean package -DskipTests -s ../../.mvn/settings.xml
```

### 清理编译产物

```bash
# 清理（保留 target 目录结构）
make clean

# 深度清理（删除所有 target 目录）
make clean-all
```

## 运行服务

### 在 VS Code 中运行

1. 打开 `Run and Debug` 面板 (`Cmd+Shift+D`)
2. 选择要运行的服务配置（例如 "Debug Gateway"）
3. 点击绿色运行按钮或按 `F5`

### 使用 Maven 运行

```bash
# 进入服务目录
cd blade-service/blade-gateway

# 运行服务
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

### Docker 部署

```bash
# 开发环境
docker-compose -f script/docker-compose/docker-compose_dev.yml up -d

# 测试环境
docker-compose -f script/docker-compose/docker-compose_test.yml up -d
```

## 服务启动顺序建议

1. **基础设施**: Nacos, MySQL, Redis
2. **认证服务**: blade-auth
3. **网关服务**: blade-gateway
4. **系统服务**: blade-system
5. **业务服务**: trade-core, trade-market 等

## 常用命令

### Makefile 命令速查

```bash
make all              # 完整编译（推荐）
make quick            # 快速编译（并行，跳过测试和文档）
make compile-ordered  # 按顺序逐步编译（调试用）
make framework        # 仅编译框架
make install          # 仅编译根项目所有子模块
make clean            # 清理编译产物
make clean-all        # 深度清理（删除所有 target）
make docker-build     # 构建所有 Docker 镜像
make list-jars        # 列出所有生成的 JAR 文件
make version          # 显示 Java/Maven 版本信息
```

### Maven 命令
```bash
# 依赖树
mvn dependency:tree

# 更新依赖
mvn clean install -U

# 跳过测试编译
mvn clean install -Dmaven.test.skip=true
```

### Docker 命令
```bash
# 构建镜像
docker build -t stellux/blade-gateway:latest ./blade-service/blade-gateway

# 查看日志
docker logs -f <container_id>

# 进入容器
docker exec -it <container_id> /bin/sh
```

## 数据库配置

SQL 脚本位置: `doc/sql/mysql/`

```bash
# 初始化数据库
mysql -u root -p < doc/sql/mysql/bladex.sql
```

## API 文档

启动服务后访问 Swagger 文档:
- 本地: http://localhost:80/doc.html
- 网关聚合文档根据配置访问

## 许可证信息

- **产品**: BladeX 商业授权
- **版权**: 上海布雷德科技有限公司
- **协议**: 详见 [LICENSE](./LICENSE) 文件
- **技术社区**: https://sns.bladex.cn

## 相关项目

### 前端项目
- **官网**: www.stellux.io
  - 仓库: https://gitlab.stellux.io/stellux-frontend/stellux_www
- **Mars Betta 官网**: www.marsbetta.com
  - 仓库: https://gitlab.stellux.io/stellux-frontend/mars-betta-www
- **移动端 APP**:
  - 仓库: https://gitlab.stellux.io/stellux-frontend/stellux_rn
  - 核心代码: https://gitlab.stellux.io/stellux-frontend/stellux_rn_chore

## 常见问题

### 1. 编译错误: 找不到符号
- 确保已执行 `mvn clean install` 安装所有依赖
- 检查 Java 版本是否为 1.8

### 2. 启动失败: 端口已被占用
- 修改配置文件中的端口号
- 或关闭占用端口的进程

### 3. 无法连接 Nacos
- 检查 Nacos 服务是否启动
- 确认配置文件中的 Nacos 地址正确

## 开发规范

- 代码格式: 使用 4 空格缩进
- 编码: UTF-8
- 提交规范: 遵循团队 Git 提交规范
- API 文档: 使用 Swagger 注解

## 联系方式

- **技术社区**: https://sns.bladex.cn
- **答疑时间**: 工作日 9:00-17:00

---

最后更新: 2025年12月1日
