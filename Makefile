# VTS 项目 Makefile
# 用于编译整个微服务项目

.PHONY: all clean install compile test package help framework services datasource blade-services trade-services docker-build docker-push docker-pull-images \
	gateway auth system license license-admin admin develop email log message resource swagger \
	trade-core trade-market trade-payment trade-activity trade-agent trade-crm trade-social trade-listener trade-operation trade-websocket

# 默认目标
.DEFAULT_GOAL := help

# Java 17 配置
export JAVA_HOME := /Users/jong-un/.sdkman/candidates/java/17.0.9-zulu
export PATH := $(JAVA_HOME)/bin:$(PATH)

# Maven 配置
MVN := mvn
MVN_SETTINGS := -s .mvn/settings.xml
MVN_OPTS := -Dmaven.test.skip=true
MVN_PARALLEL := -T 4C

# 项目版本
VERSION := 3.3.1.RELEASE

# 颜色输出
GREEN := \033[0;32m
YELLOW := \033[0;33m
RED := \033[0;31m
NC := \033[0m # No Color

# ==================== 帮助信息 ====================
help: ## 显示帮助信息
	@echo "$(GREEN)VTS 项目编译工具$(NC)"
	@echo ""
	@echo "$(YELLOW)可用命令：$(NC)"
	@grep -E '^[a-zA-Z_-]+:.*?## .*$$' $(MAKEFILE_LIST) | awk 'BEGIN {FS = ":.*?## "}; {printf "  $(GREEN)%-20s$(NC) %s\n", $$1, $$2}'
	@echo ""
	@echo "$(YELLOW)编译顺序：$(NC)"
	@echo "  1. make framework      # 编译框架模块"
	@echo "  2. make all            # 编译所有模块"
	@echo ""
	@echo "$(YELLOW)blade-service 单服务：$(NC)"
	@echo "  gateway / auth / system / license / license-admin / admin / develop / email / log / message / resource / swagger"
	@echo ""
	@echo "$(YELLOW)trade-service 单服务：$(NC)"
	@echo "  trade-core / trade-market / trade-payment / trade-activity / trade-agent / trade-crm / trade-social / trade-listener / trade-operation / trade-websocket"
	@echo ""

# ==================== 完整编译 ====================
all: check-env framework install ## 编译整个项目（推荐）
	@echo "$(GREEN)✅ 所有模块编译完成！$(NC)"

# ==================== 环境检查 ====================
check-env: ## 检查编译环境
	@echo "$(YELLOW)>>> 检查编译环境...$(NC)"
	@java -version
	@echo ""
	@$(MVN) -version
	@echo ""

# ==================== 安装前置依赖 ====================
# 注意：misc/ 依赖已上传到 GitHub Packages，Maven 会自动下载
# 如需手动安装到本地，可取消注释下面的命令
# install-deps: ## 安装项目所需的第三方依赖到本地Maven仓库
# 	@echo "$(YELLOW)>>> 安装前置依赖...$(NC)"
# 	@cd misc && $(MVN) install:install-file -Dfile=taobao-sdk-20201116.jar -DgroupId=com.taobao -DartifactId=taobao-sdk -Dversion=20201116 -Dpackaging=jar -DpomFile=taobao-sdk-20201116.pom
# 	@cd misc && $(MVN) install:install-file -Dfile=smsi-sdk-1.0.0.jar -DgroupId=org.smsi -DartifactId=smsi-sdk -Dversion=1.0.0 -Dpackaging=jar -DpomFile=smsi-sdk-1.0.0.pom
# 	@cd misc && $(MVN) install:install-file -Dfile=cregis-java-sdk-3.0.0.pom -DgroupId=com.cregis -DartifactId=cregis-java-sdk -Dversion=3.0.0 -Dpackaging=pom
# 	@cd misc && $(MVN) install:install-file -Dfile=cregis-sdk-core-3.0.0.jar -DgroupId=com.cregis -DartifactId=cregis-sdk-core -Dversion=3.0.0 -Dpackaging=jar -DpomFile=cregis-sdk-core-3.0.0.pom
# 	@cd misc && $(MVN) install:install-file -Dfile=cregis-sdk-spring-boot-starter-3.0.0.jar -DgroupId=com.cregis -DartifactId=cregis-sdk-spring-boot-starter -Dversion=3.0.0 -Dpackaging=jar -DpomFile=cregis-sdk-spring-boot-starter-3.0.0.pom
# 	@echo "$(GREEN)✅ 前置依赖安装完成$(NC)"
# 	@echo ""

# ==================== 框架编译 ====================
framework: ## 编译 bladex-framework 框架
	@echo "$(YELLOW)>>> 编译框架模块 bladex-framework...$(NC)"
	@cd bladex-framework && $(MVN) clean install $(MVN_OPTS) -s ../.mvn/settings.xml
	@echo "$(GREEN)✅ 框架编译完成$(NC)"
	@echo ""

# ==================== 根项目编译 ====================
install: ## 编译并安装所有模块到本地仓库（并行 -T 4C）
	@echo "$(YELLOW)>>> 编译根项目（包含所有子模块）...$(NC)"
	@$(MVN) clean install $(MVN_OPTS) $(MVN_SETTINGS) $(MVN_PARALLEL)
	@echo "$(GREEN)✅ 根项目编译完成$(NC)"
	@echo ""

# ==================== 仅打包不安装 ====================
package: check-env framework ## 仅打包，不安装到本地仓库
	@echo "$(YELLOW)>>> 打包所有模块...$(NC)"
	@$(MVN) clean package $(MVN_OPTS) $(MVN_SETTINGS) $(MVN_PARALLEL)
	@echo "$(GREEN)✅ 打包完成$(NC)"

# ==================== 分模块编译 ====================
blade-common: ## 编译 blade-common 模块
	@echo "$(YELLOW)>>> 编译 blade-common...$(NC)"
	@cd blade-common && $(MVN) clean install $(MVN_OPTS) -s ../.mvn/settings.xml

blade-service-api: ## 编译 blade-service-api 模块
	@echo "$(YELLOW)>>> 编译 blade-service-api...$(NC)"
	@cd blade-service-api && $(MVN) clean install $(MVN_OPTS) -s ../.mvn/settings.xml

trade-service-api: ## 编译 trade-service-api 模块
	@echo "$(YELLOW)>>> 编译 trade-service-api...$(NC)"
	@cd trade-service-api && $(MVN) clean install $(MVN_OPTS) -s ../.mvn/settings.xml

datasource: ## 编译数据源适配器 trade-datasource-jar
	@echo "$(YELLOW)>>> 编译数据源适配器 trade-datasource-jar...$(NC)"
	@cd trade-datasource-jar && $(MVN) clean install $(MVN_OPTS) -s ../.mvn/settings.xml

blade-services: ## 编译所有 blade-service 服务
	@echo "$(YELLOW)>>> 编译 blade-service 服务...$(NC)"
	@cd blade-service && $(MVN) clean install $(MVN_OPTS) -s ../.mvn/settings.xml

trade-services: ## 编译所有 trade-service 服务
	@echo "$(YELLOW)>>> 编译 trade-service 服务...$(NC)"
	@cd trade-service && $(MVN) clean install $(MVN_OPTS) -s ../.mvn/settings.xml

# ==================== 按顺序编译 ====================
compile-ordered: check-env ## 按依赖顺序逐个编译（调试用）
	@echo "$(YELLOW)>>> 按依赖顺序编译所有模块...$(NC)"
	@make framework
	@make blade-common
	@make blade-service-api
	@make trade-service-api
	@make datasource
	@make blade-services
	@make trade-services
	@echo "$(GREEN)✅ 按顺序编译完成！$(NC)"

# ==================== 清理 ====================
clean: ## 清理所有编译产物
	@echo "$(YELLOW)>>> 清理所有模块...$(NC)"
	@$(MVN) clean $(MVN_SETTINGS)
	@cd bladex-framework && $(MVN) clean -s ../.mvn/settings.xml
	@echo "$(GREEN)✅ 清理完成$(NC)"

clean-all: clean ## 清理所有编译产物（包括 target 目录）
	@echo "$(YELLOW)>>> 深度清理...$(NC)"
	@find . -type d -name "target" -exec rm -rf {} + 2>/dev/null || true
	@echo "$(GREEN)✅ 深度清理完成$(NC)"

# ==================== 测试 ====================
test: ## 运行所有测试
	@echo "$(YELLOW)>>> 运行测试...$(NC)"
	@$(MVN) test $(MVN_SETTINGS)

# ==================== Docker 相关 ====================
DAOCLOUD_MIRROR := docker.m.daocloud.io
DOCKER_BUILD_PROXY := http://host.docker.internal:7890

docker-pull-images: ## 通过 DaoCloud 拉取基础镜像
	@echo "$(YELLOW)>>> 拉取基础镜像 (DaoCloud 加速)...$(NC)"
	docker pull $(DAOCLOUD_MIRROR)/library/eclipse-temurin:17-jre-jammy
	docker tag $(DAOCLOUD_MIRROR)/library/eclipse-temurin:17-jre-jammy eclipse-temurin:17-jre-alpine
	docker pull $(DAOCLOUD_MIRROR)/library/nginx:1.26.3
	docker tag $(DAOCLOUD_MIRROR)/library/nginx:1.26.3 nginx:1.26.3
	@echo "$(GREEN)✅ 基础镜像拉取完成$(NC)"

docker-build: ## 构建所有 Docker 镜像
	@echo "$(YELLOW)>>> 构建 Docker 镜像...$(NC)"
	@$(MVN) clean package docker:build \
		-Dmaven.test.skip=true \
		-Ddocker.namespace=vts \
		-Ddocker.buildArg.http_proxy=$(DOCKER_BUILD_PROXY) \
		-Ddocker.buildArg.https_proxy=$(DOCKER_BUILD_PROXY) \
		$(MVN_SETTINGS) $(MVN_PARALLEL)
	@echo "$(GREEN)✅ Docker 镜像构建完成$(NC)"

docker-push: ## 推送 Docker 镜像到仓库
	@echo "$(YELLOW)>>> 推送 Docker 镜像...$(NC)"
	@$(MVN) docker:push $(MVN_SETTINGS)
	@echo "$(GREEN)✅ Docker 镜像推送完成$(NC)"

# ==================== 快速编译（开发模式） ====================
quick: ## 快速编译（跳过测试和文档）
	@echo "$(YELLOW)>>> 快速编译模式...$(NC)"
	@$(MVN) clean install -DskipTests -Dmaven.javadoc.skip=true $(MVN_SETTINGS) $(MVN_PARALLEL)
	@echo "$(GREEN)✅ 快速编译完成$(NC)"

incremental: ## 增量编译（不清理，仅编译变更）
	@echo "$(YELLOW)>>> 增量编译模式（不执行 clean）...$(NC)"
	@cd bladex-framework && $(MVN) install $(MVN_OPTS) -s ../.mvn/settings.xml
	@$(MVN) install $(MVN_OPTS) $(MVN_SETTINGS)
	@echo "$(GREEN)✅ 增量编译完成$(NC)"

# ==================== 仅编译特定服务 ====================
# --- blade-service 各服务 ---
gateway: ## 编译 blade-gateway
	@echo "$(YELLOW)>>> 编译 blade-gateway...$(NC)"
	@cd blade-service/blade-gateway && $(MVN) clean package $(MVN_OPTS) -s ../../.mvn/settings.xml
	@echo "$(GREEN)✅ blade-gateway 编译完成$(NC)"

auth: ## 编译 blade-auth
	@echo "$(YELLOW)>>> 编译 blade-auth...$(NC)"
	@cd blade-service/blade-auth && $(MVN) clean package $(MVN_OPTS) -s ../../.mvn/settings.xml
	@echo "$(GREEN)✅ blade-auth 编译完成$(NC)"

system: ## 编译 blade-system
	@echo "$(YELLOW)>>> 编译 blade-system...$(NC)"
	@cd blade-service/blade-system && $(MVN) clean package $(MVN_OPTS) -s ../../.mvn/settings.xml
	@echo "$(GREEN)✅ blade-system 编译完成$(NC)"

license: ## 编译 blade-license
	@echo "$(YELLOW)>>> 编译 blade-license...$(NC)"
	@cd blade-service/blade-license && $(MVN) clean package $(MVN_OPTS) -s ../../.mvn/settings.xml
	@echo "$(GREEN)✅ blade-license 编译完成$(NC)"

license-admin: ## 编译 blade-license-admin
	@echo "$(YELLOW)>>> 编译 blade-license-admin...$(NC)"
	@cd blade-service/blade-license-admin && $(MVN) clean package $(MVN_OPTS) -s ../../.mvn/settings.xml
	@echo "$(GREEN)✅ blade-license-admin 编译完成$(NC)"

admin: ## 编译 blade-admin
	@echo "$(YELLOW)>>> 编译 blade-admin...$(NC)"
	@cd blade-service/blade-admin && $(MVN) clean package $(MVN_OPTS) -s ../../.mvn/settings.xml
	@echo "$(GREEN)✅ blade-admin 编译完成$(NC)"

develop: ## 编译 blade-develop
	@echo "$(YELLOW)>>> 编译 blade-develop...$(NC)"
	@cd blade-service/blade-develop && $(MVN) clean package $(MVN_OPTS) -s ../../.mvn/settings.xml
	@echo "$(GREEN)✅ blade-develop 编译完成$(NC)"

email: ## 编译 blade-email
	@echo "$(YELLOW)>>> 编译 blade-email...$(NC)"
	@cd blade-service/blade-email && $(MVN) clean package $(MVN_OPTS) -s ../../.mvn/settings.xml
	@echo "$(GREEN)✅ blade-email 编译完成$(NC)"

log: ## 编译 blade-log
	@echo "$(YELLOW)>>> 编译 blade-log...$(NC)"
	@cd blade-service/blade-log && $(MVN) clean package $(MVN_OPTS) -s ../../.mvn/settings.xml
	@echo "$(GREEN)✅ blade-log 编译完成$(NC)"

message: ## 编译 blade-message
	@echo "$(YELLOW)>>> 编译 blade-message...$(NC)"
	@cd blade-service/blade-message && $(MVN) clean package $(MVN_OPTS) -s ../../.mvn/settings.xml
	@echo "$(GREEN)✅ blade-message 编译完成$(NC)"

resource: ## 编译 blade-resource
	@echo "$(YELLOW)>>> 编译 blade-resource...$(NC)"
	@cd blade-service/blade-resource && $(MVN) clean package $(MVN_OPTS) -s ../../.mvn/settings.xml
	@echo "$(GREEN)✅ blade-resource 编译完成$(NC)"

swagger: ## 编译 blade-swagger
	@echo "$(YELLOW)>>> 编译 blade-swagger...$(NC)"
	@cd blade-service/blade-swagger && $(MVN) clean package $(MVN_OPTS) -s ../../.mvn/settings.xml
	@echo "$(GREEN)✅ blade-swagger 编译完成$(NC)"

# --- trade-service 各服务 ---
trade-core: ## 编译 trade-core
	@echo "$(YELLOW)>>> 编译 trade-core...$(NC)"
	@cd trade-service/trade-core && $(MVN) clean package $(MVN_OPTS) -s ../../.mvn/settings.xml
	@echo "$(GREEN)✅ trade-core 编译完成$(NC)"

trade-market: ## 编译 trade-market
	@echo "$(YELLOW)>>> 编译 trade-market...$(NC)"
	@cd trade-service/trade-market && $(MVN) clean package $(MVN_OPTS) -s ../../.mvn/settings.xml
	@echo "$(GREEN)✅ trade-market 编译完成$(NC)"

trade-payment: ## 编译 trade-payment
	@echo "$(YELLOW)>>> 编译 trade-payment...$(NC)"
	@cd trade-service/trade-payment && $(MVN) clean package $(MVN_OPTS) -s ../../.mvn/settings.xml
	@echo "$(GREEN)✅ trade-payment 编译完成$(NC)"

trade-activity: ## 编译 trade-activity
	@echo "$(YELLOW)>>> 编译 trade-activity...$(NC)"
	@cd trade-service/trade-activity && $(MVN) clean package $(MVN_OPTS) -s ../../.mvn/settings.xml
	@echo "$(GREEN)✅ trade-activity 编译完成$(NC)"

trade-agent: ## 编译 trade-agent
	@echo "$(YELLOW)>>> 编译 trade-agent...$(NC)"
	@cd trade-service/trade-agent && $(MVN) clean package $(MVN_OPTS) -s ../../.mvn/settings.xml
	@echo "$(GREEN)✅ trade-agent 编译完成$(NC)"

trade-crm: ## 编译 trade-crm
	@echo "$(YELLOW)>>> 编译 trade-crm...$(NC)"
	@cd trade-service/trade-crm && $(MVN) clean package $(MVN_OPTS) -s ../../.mvn/settings.xml
	@echo "$(GREEN)✅ trade-crm 编译完成$(NC)"

trade-social: ## 编译 trade-social
	@echo "$(YELLOW)>>> 编译 trade-social...$(NC)"
	@cd trade-service/trade-social && $(MVN) clean package $(MVN_OPTS) -s ../../.mvn/settings.xml
	@echo "$(GREEN)✅ trade-social 编译完成$(NC)"

trade-listener: ## 编译 trade-listener
	@echo "$(YELLOW)>>> 编译 trade-listener...$(NC)"
	@cd trade-service/trade-listener && $(MVN) clean package $(MVN_OPTS) -s ../../.mvn/settings.xml
	@echo "$(GREEN)✅ trade-listener 编译完成$(NC)"

trade-operation: ## 编译 trade-operation
	@echo "$(YELLOW)>>> 编译 trade-operation...$(NC)"
	@cd trade-service/trade-operation && $(MVN) clean package $(MVN_OPTS) -s ../../.mvn/settings.xml
	@echo "$(GREEN)✅ trade-operation 编译完成$(NC)"

trade-websocket: ## 编译 trade-websocket
	@echo "$(YELLOW)>>> 编译 trade-websocket...$(NC)"
	@cd trade-service/trade-websocket && $(MVN) clean package $(MVN_OPTS) -s ../../.mvn/settings.xml
	@echo "$(GREEN)✅ trade-websocket 编译完成$(NC)"

# ==================== 查看编译结果 ====================
list-jars: ## 列出所有生成的 JAR 文件
	@echo "$(YELLOW)>>> 查找生成的 JAR 文件...$(NC)"
	@find . -name "*.jar" -path "*/target/*" -not -path "*/original-*" | grep -v "\.flattened" | sort

# ==================== 版本信息 ====================
version: ## 显示项目版本信息
	@echo "$(GREEN)项目版本: $(VERSION)$(NC)"
	@echo "JDK 版本:"
	@java -version
	@echo ""
	@echo "Maven 版本:"
	@$(MVN) -version
