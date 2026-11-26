# VTS 项目 Makefile
# 用于编译整个微服务项目

.PHONY: all clean install compile test package help framework services datasource blade-services trade-services docker-build docker-push docker-pull-images \
	gateway auth system license license-admin admin develop email log message resource swagger \
	trade-core trade-market trade-payment trade-activity trade-agent trade-crm trade-social trade-listener trade-operation trade-websocket \
	docker-gateway docker-auth docker-system docker-log docker-admin docker-email docker-message docker-resource docker-swagger \
	deploy-gateway deploy-auth deploy-system deploy-log deploy-admin deploy-email deploy-message deploy-resource deploy-swagger deploy-blade-services \
	docker-trade-core docker-trade-crm docker-trade-market docker-trade-websocket docker-trade-social docker-trade-operation docker-trade-payment docker-trade-listener \
	deploy-trade-core deploy-trade-crm deploy-trade-market deploy-trade-websocket deploy-trade-social deploy-trade-operation deploy-trade-payment deploy-trade-listener deploy-trade-services \
	build-crm-manager docker-crm-manager deploy-crm-manager

# 默认目标
.DEFAULT_GOAL := help

# Java 17 配置
# Prefer the caller's JAVA_HOME. When it is unset, use the java executable on PATH.
JAVA_HOME ?=
ifneq ($(strip $(JAVA_HOME)),)
export JAVA_HOME
export PATH := $(JAVA_HOME)/bin:$(PATH)
endif

# Maven 配置
MVN := mvn
MVN_SETTINGS := -s .mvn/settings.xml
MVN_OPTS := -Dmaven.test.skip=true
MVN_PARALLEL := -T 4C

# 项目版本
VERSION := 4.7.0.RELEASE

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
	@echo "$(YELLOW)blade-service 镜像构建（编译+docker build）：$(NC)"
	@echo "  docker-gateway / docker-auth / docker-system / docker-log / docker-admin / docker-email / docker-message / docker-resource / docker-swagger"
	@echo ""
	@echo "$(YELLOW)blade-service 一键部署（编译+镜像+重建容器）：$(NC)"
	@echo "  deploy-gateway / deploy-auth / deploy-system / deploy-log / deploy-admin"
	@echo "  deploy-email / deploy-message / deploy-resource / deploy-swagger"
	@echo "  deploy-blade-services  ← 全量部署所有 blade-service"
	@echo ""
	@echo "$(YELLOW)trade-service 部署：$(NC)"
	@echo "  deploy-trade-core / deploy-trade-crm / deploy-trade-market / deploy-trade-payment"
	@echo "  deploy-trade-listener / deploy-trade-operation / deploy-trade-social / deploy-trade-websocket"
	@echo "  deploy-trade-services  ← 全量部署所有 trade-service"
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
install-deps: ## 安装项目所需的第三方依赖到本地Maven仓库
	@echo "$(YELLOW)>>> 安装前置依赖...$(NC)"
	@cd misc && $(MVN) install:install-file -Dfile=taobao-sdk-20201116.jar -DgroupId=com.taobao -DartifactId=taobao-sdk -Dversion=20201116 -Dpackaging=jar -DpomFile=taobao-sdk-20201116.pom
	@cd misc && $(MVN) install:install-file -Dfile=smsi-sdk-1.0.0.jar -DgroupId=org.smsi -DartifactId=smsi-sdk -Dversion=1.0.0 -Dpackaging=jar -DpomFile=smsi-sdk-1.0.0.pom
	@cd misc && $(MVN) install:install-file -Dfile=cregis-java-sdk-3.0.0.pom -DgroupId=com.cregis -DartifactId=cregis-java-sdk -Dversion=3.0.0 -Dpackaging=pom
	@cd misc && $(MVN) install:install-file -Dfile=cregis-sdk-core-3.0.0.jar -DgroupId=com.cregis -DartifactId=cregis-sdk-core -Dversion=3.0.0 -Dpackaging=jar -DpomFile=cregis-sdk-core-3.0.0.pom
	@cd misc && $(MVN) install:install-file -Dfile=cregis-sdk-spring-boot-starter-3.0.0.jar -DgroupId=com.cregis -DartifactId=cregis-sdk-spring-boot-starter -Dversion=3.0.0 -Dpackaging=jar -DpomFile=cregis-sdk-spring-boot-starter-3.0.0.pom
	@cd misc && $(MVN) install:install-file -Dfile=ojdbc7-12.2.0.1.jar -DgroupId=com.oracle -DartifactId=ojdbc7 -Dversion=12.2.0.1 -Dpackaging=jar -DpomFile=ojdbc7-12.2.0.1.pom
	@cd misc && $(MVN) install:install-file -Dfile=ojdbc17-23.8.0.25.04.jar -DgroupId=com.oracle.database.jdbc -DartifactId=ojdbc17 -Dversion=23.8.0.25.04 -Dpackaging=jar -DpomFile=ojdbc17-23.8.0.25.04.pom
	@cd misc && $(MVN) install:install-file -Dfile=yasdb-jdbc-21.1.0.4.8.jar -DgroupId=com.yashandb.jdbc -DartifactId=yasdb-jdbc -Dversion=21.1.0.4.8 -Dpackaging=jar -DpomFile=yasdb-jdbc-21.1.0.4.8.pom
	@cd misc && $(MVN) install:install-file -Dfile=DmJdbcDriver18-8.1.2.141.jar -DgroupId=com.dameng -DartifactId=DmJdbcDriver18 -Dversion=8.1.2.141 -Dpackaging=jar -DpomFile=DmJdbcDriver18-8.1.2.141.pom
	@cd misc && $(MVN) install:install-file -Dfile=DmJdbcDriver18-8.1.3.62.jar -DgroupId=com.dameng -DartifactId=DmJdbcDriver18 -Dversion=8.1.3.62 -Dpackaging=jar -DpomFile=DmJdbcDriver18-8.1.3.62.pom
	@cd misc && $(MVN) install:install-file -Dfile=kingbase8-9.0.1.jre7.jar -DgroupId=cn.com.kingbase -DartifactId=kingbase8 -Dversion=9.0.1.jre7 -Dpackaging=jar -DpomFile=kingbase8-9.0.1.jre7.pom
	@cd misc && $(MVN) install:install-file -Dfile=qcloudsms-java-1.0.8.jar -DgroupId=com.github.qcloudsms -DartifactId=qcloudsms-java -Dversion=1.0.8 -Dpackaging=jar -DpomFile=qcloudsms-java-1.0.8.pom
	@echo "$(GREEN)✅ 前置依赖安装完成$(NC)"
	@echo ""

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
DOCKER_BUILD_PROXY := http://host.docker.internal:64182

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

# ==================== Docker Compose 路径 ====================
COMPOSE_FILE := deploy/docker-compose/docker-compose_dev.yml
DOCKER_COMPOSE := docker compose -p vts-projects -f $(COMPOSE_FILE)

# ==================== Blade 服务镜像构建（单服务）====================
# 用法: make docker-{服务名}   例: make docker-gateway  make docker-auth
docker-gateway: gateway ## 编译 + 构建 blade-gateway 镜像
	@cd blade-service/blade-gateway && docker build -t vts/blade-gateway:$(VERSION) .
	@echo "$(GREEN)✅ vts/blade-gateway:$(VERSION) 镜像构建完成$(NC)"

docker-auth: auth ## 编译 + 构建 blade-auth 镜像
	@cd blade-service/blade-auth && docker build -t vts/blade-auth:$(VERSION) .
	@echo "$(GREEN)✅ vts/blade-auth:$(VERSION) 镜像构建完成$(NC)"

docker-system: system ## 编译 + 构建 blade-system 镜像
	@cd blade-service/blade-system && docker build -t vts/blade-system:$(VERSION) .
	@echo "$(GREEN)✅ vts/blade-system:$(VERSION) 镜像构建完成$(NC)"

docker-log: log ## 编译 + 构建 blade-log 镜像
	@cd blade-service/blade-log && docker build -t vts/blade-log:$(VERSION) .
	@echo "$(GREEN)✅ vts/blade-log:$(VERSION) 镜像构建完成$(NC)"

docker-admin: admin ## 编译 + 构建 blade-admin 镜像
	@cd blade-service/blade-admin && docker build -t vts/blade-admin:$(VERSION) .
	@echo "$(GREEN)✅ vts/blade-admin:$(VERSION) 镜像构建完成$(NC)"

docker-email: email ## 编译 + 构建 blade-email 镜像
	@cd blade-service/blade-email && docker build -t vts/blade-email:$(VERSION) .
	@echo "$(GREEN)✅ vts/blade-email:$(VERSION) 镜像构建完成$(NC)"

docker-message: message ## 编译 + 构建 blade-message 镜像
	@cd blade-service/blade-message && docker build -t vts/blade-message:$(VERSION) .
	@echo "$(GREEN)✅ vts/blade-message:$(VERSION) 镜像构建完成$(NC)"

docker-resource: resource ## 编译 + 构建 blade-resource 镜像
	@cd blade-service/blade-resource && docker build -t vts/blade-resource:$(VERSION) .
	@echo "$(GREEN)✅ vts/blade-resource:$(VERSION) 镜像构建完成$(NC)"

docker-swagger: swagger ## 编译 + 构建 blade-swagger 镜像
	@cd blade-service/blade-swagger && docker build -t vts/blade-swagger:$(VERSION) .
	@echo "$(GREEN)✅ vts/blade-swagger:$(VERSION) 镜像构建完成$(NC)"

# ==================== Blade 服务一键部署（单服务）====================
# 编译 → 构建镜像 → docker-compose 重建容器
# 用法: make deploy-{服务名}   例: make deploy-gateway  make deploy-auth

deploy-gateway: docker-gateway ## 部署 blade-gateway（编译+镜像+重启容器）
	@docker rm -f blade-gateway 2>/dev/null || true
	@$(DOCKER_COMPOSE) up -d --no-deps --force-recreate blade-gateway
	@echo "$(GREEN)✅ blade-gateway 部署完成$(NC)"

deploy-auth: docker-auth ## 部署 blade-auth（编译+镜像+重启容器）
	@docker rm -f blade-auth 2>/dev/null || true
	@$(DOCKER_COMPOSE) up -d --no-deps --force-recreate blade-auth
	@echo "$(GREEN)✅ blade-auth 部署完成$(NC)"

deploy-system: docker-system ## 部署 blade-system（编译+镜像+重启容器）
	@docker rm -f blade-system 2>/dev/null || true
	@$(DOCKER_COMPOSE) up -d --no-deps --force-recreate blade-system
	@echo "$(GREEN)✅ blade-system 部署完成$(NC)"

deploy-log: docker-log ## 部署 blade-log（编译+镜像+重启容器）
	@docker rm -f blade-log 2>/dev/null || true
	@$(DOCKER_COMPOSE) up -d --no-deps --force-recreate blade-log
	@echo "$(GREEN)✅ blade-log 部署完成$(NC)"

deploy-admin: docker-admin ## 部署 blade-admin（编译+镜像+重启容器）
	@docker rm -f blade-admin 2>/dev/null || true
	@$(DOCKER_COMPOSE) up -d --no-deps --force-recreate blade-admin
	@echo "$(GREEN)✅ blade-admin 部署完成$(NC)"

deploy-email: docker-email ## 部署 blade-email（编译+镜像+重启容器）
	@docker rm -f blade-email 2>/dev/null || true
	@$(DOCKER_COMPOSE) up -d --no-deps --force-recreate blade-email
	@echo "$(GREEN)✅ blade-email 部署完成$(NC)"

deploy-message: docker-message ## 部署 blade-message（编译+镜像+重启容器）
	@docker rm -f blade-message 2>/dev/null || true
	@$(DOCKER_COMPOSE) up -d --no-deps --force-recreate blade-message
	@echo "$(GREEN)✅ blade-message 部署完成$(NC)"

deploy-resource: docker-resource ## 部署 blade-resource（编译+镜像+重启容器）
	@docker rm -f blade-resource 2>/dev/null || true
	@$(DOCKER_COMPOSE) up -d --no-deps --force-recreate blade-resource
	@echo "$(GREEN)✅ blade-resource 部署完成$(NC)"

deploy-swagger: docker-swagger ## 部署 blade-swagger（编译+镜像+重启容器）
	@docker rm -f blade-swagger 2>/dev/null || true
	@$(DOCKER_COMPOSE) up -d --no-deps --force-recreate blade-swagger
	@echo "$(GREEN)✅ blade-swagger 部署完成$(NC)"

# ==================== Blade 服务全量部署 ====================
deploy-blade-services: blade-services ## 编译所有 blade-service → 构建镜像 → 重建所有容器
	@echo "$(YELLOW)>>> 构建 blade-service 所有镜像...$(NC)"
	@for svc in blade-gateway blade-auth blade-system blade-log blade-admin blade-email blade-message blade-resource blade-swagger; do \
		echo "  Building vts/$$svc:$(VERSION)..."; \
		cd $(CURDIR)/blade-service/$$svc && docker build -t vts/$$svc:$(VERSION) . ; \
	done
	@echo "$(YELLOW)>>> 删除旧容器...$(NC)"
	@docker rm -f blade-gateway blade-auth blade-system blade-log blade-admin blade-email blade-message blade-resource blade-swagger 2>/dev/null || true
	@echo "$(YELLOW)>>> 重建 blade-service 所有容器...$(NC)"
	@$(DOCKER_COMPOSE) up -d --no-deps --force-recreate \
		blade-gateway blade-auth blade-system blade-log blade-admin blade-email blade-message blade-resource blade-swagger
	@echo "$(GREEN)✅ 所有 blade-service 部署完成$(NC)"

# ==================== Trade 服务镜像构建 ====================
docker-trade-core: trade-core ## 编译 + 构建 trade-core 镜像
	@cd trade-service/trade-core && docker build -t vts/trade-core:$(VERSION) .
	@echo "$(GREEN)✅ vts/trade-core:$(VERSION) 镜像构建完成$(NC)"

docker-trade-crm: trade-crm ## 编译 + 构建 trade-crm 镜像
	@cd trade-service/trade-crm && docker build -t vts/trade-crm:$(VERSION) .
	@echo "$(GREEN)✅ vts/trade-crm:$(VERSION) 镜像构建完成$(NC)"

docker-trade-market: trade-market ## 编译 + 构建 trade-market 镜像
	@cd trade-service/trade-market && docker build -t vts/trade-market:$(VERSION) .
	@echo "$(GREEN)✅ vts/trade-market:$(VERSION) 镜像构建完成$(NC)"

docker-trade-websocket: trade-websocket ## 编译 + 构建 trade-websocket 镜像
	@cd trade-service/trade-websocket && docker build -t vts/trade-websocket:$(VERSION) .
	@echo "$(GREEN)✅ vts/trade-websocket:$(VERSION) 镜像构建完成$(NC)"

docker-trade-social: trade-social ## 编译 + 构建 trade-social 镜像
	@cd trade-service/trade-social && docker build -t vts/trade-social:$(VERSION) .
	@echo "$(GREEN)✅ vts/trade-social:$(VERSION) 镜像构建完成$(NC)"

docker-trade-operation: trade-operation ## 编译 + 构建 trade-operation 镜像
	@cd trade-service/trade-operation && docker build -t vts/trade-operation:$(VERSION) .
	@echo "$(GREEN)✅ vts/trade-operation:$(VERSION) 镜像构建完成$(NC)"

docker-trade-payment: trade-payment ## 编译 + 构建 trade-payment 镜像
	@cd trade-service/trade-payment && docker build -t vts/trade-payment:$(VERSION) .
	@echo "$(GREEN)✅ vts/trade-payment:$(VERSION) 镜像构建完成$(NC)"

docker-trade-listener: trade-listener ## 编译 + 构建 trade-listener 镜像
	@cd trade-service/trade-listener && docker build -t vts/trade-listener:$(VERSION) .
	@echo "$(GREEN)✅ vts/trade-listener:$(VERSION) 镜像构建完成$(NC)"

# ==================== Trade 服务一键部署（单服务）====================
# 用法: make deploy-trade-{服务名}   例: make deploy-trade-crm  make deploy-trade-payment

deploy-trade-core: docker-trade-core ## 部署 trade-core（编译+镜像+重启容器）
	@docker rm -f trade-core 2>/dev/null || true
	@$(DOCKER_COMPOSE) up -d --no-deps --force-recreate trade-core
	@echo "$(GREEN)✅ trade-core 部署完成$(NC)"

deploy-trade-crm: docker-trade-crm ## 部署 trade-crm（编译+镜像+重启容器）
	@docker rm -f trade-crm 2>/dev/null || true
	@$(DOCKER_COMPOSE) up -d --no-deps --force-recreate trade-crm
	@echo "$(GREEN)✅ trade-crm 部署完成$(NC)"

deploy-trade-market: docker-trade-market ## 部署 trade-market（编译+镜像+重启容器）
	@docker rm -f trade-market 2>/dev/null || true
	@$(DOCKER_COMPOSE) up -d --no-deps --force-recreate trade-market
	@echo "$(GREEN)✅ trade-market 部署完成$(NC)"

deploy-trade-websocket: docker-trade-websocket ## 部署 trade-websocket（编译+镜像+重启容器）
	@docker rm -f trade-websocket 2>/dev/null || true
	@$(DOCKER_COMPOSE) up -d --no-deps --force-recreate trade-websocket
	@echo "$(GREEN)✅ trade-websocket 部署完成$(NC)"

deploy-trade-social: docker-trade-social ## 部署 trade-social（编译+镜像+重启容器）
	@docker rm -f trade-social 2>/dev/null || true
	@$(DOCKER_COMPOSE) up -d --no-deps --force-recreate trade-social
	@echo "$(GREEN)✅ trade-social 部署完成$(NC)"

deploy-trade-operation: docker-trade-operation ## 部署 trade-operation（编译+镜像+重启容器）
	@docker rm -f trade-operation 2>/dev/null || true
	@$(DOCKER_COMPOSE) up -d --no-deps --force-recreate trade-operation
	@echo "$(GREEN)✅ trade-operation 部署完成$(NC)"

deploy-trade-payment: docker-trade-payment ## 部署 trade-payment（编译+镜像+重启容器）
	@docker rm -f trade-payment 2>/dev/null || true
	@$(DOCKER_COMPOSE) up -d --no-deps --force-recreate trade-payment
	@echo "$(GREEN)✅ trade-payment 部署完成$(NC)"

deploy-trade-listener: docker-trade-listener ## 部署 trade-listener（编译+镜像+重启容器）
	@docker rm -f trade-listener 2>/dev/null || true
	@$(DOCKER_COMPOSE) up -d --no-deps --force-recreate trade-listener
	@echo "$(GREEN)✅ trade-listener 部署完成$(NC)"

# ==================== CRM 前端（vts-crm-manager）====================
build-crm-manager: ## 构建 vts-crm-manager 前端（npm run build）
	@echo "$(YELLOW)>>> 构建 vts-crm-manager 前端...$(NC)"
	@cd vts-crm-manager && NODE_ENV=production npm run build
	@echo "$(GREEN)✅ vts-crm-manager 前端构建完成$(NC)"

docker-crm-manager: ## 构建 vts-crm-manager Docker 镜像（含 npm build）
	@echo "$(YELLOW)>>> 构建 vts-crm-manager Docker 镜像...$(NC)"
	@cd vts-crm-manager && docker build -t vts/web-trade-crm-manager:$(VERSION) .
	@echo "$(GREEN)✅ vts/web-trade-crm-manager:$(VERSION) 镜像构建完成$(NC)"

deploy-crm-manager: docker-crm-manager ## 部署 vts-crm-manager（构建镜像+重启容器）
	@docker rm -f web-trade-crm-manager 2>/dev/null || true
	@$(DOCKER_COMPOSE) up -d --no-deps --force-recreate web-trade-crm-manager
	@echo "$(GREEN)✅ web-trade-crm-manager 部署完成（http://localhost:8090）$(NC)"

# ==================== Trade 服务全量部署 ====================
deploy-trade-services: trade-services ## 编译所有 trade-service → 构建镜像 → 重建所有容器
	@echo "$(YELLOW)>>> 构建 trade-service 所有镜像...$(NC)"
	@for svc in trade-core trade-crm trade-market trade-websocket trade-social trade-operation trade-payment trade-listener; do \
		echo "  Building vts/$$svc:$(VERSION)..."; \
		cd $(CURDIR)/trade-service/$$svc && docker build -t vts/$$svc:$(VERSION) . ; \
	done
	@echo "$(YELLOW)>>> 删除旧容器...$(NC)"
	@docker rm -f trade-core trade-crm trade-market trade-websocket trade-social trade-operation trade-payment trade-listener 2>/dev/null || true
	@echo "$(YELLOW)>>> 重建 trade-service 所有容器...$(NC)"
	@$(DOCKER_COMPOSE) up -d --no-deps --force-recreate \
		trade-core trade-crm trade-market trade-websocket trade-social trade-operation trade-payment trade-listener
	@echo "$(GREEN)✅ 所有 trade-service 部署完成$(NC)"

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
