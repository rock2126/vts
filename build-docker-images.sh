#!/bin/bash

# 使用阿里云基础镜像构建所有服务的 Docker 镜像
set -e

BASE_IMAGE="registry.cn-hangzhou.aliyuncs.com/zhengqing/openjdk:8-jre-alpine"
VERSION="3.3.1.RELEASE"
NAMESPACE="stellux"

echo "======================================"
echo "构建 Stellux Docker 镜像"
echo "基础镜像: $BASE_IMAGE"
echo "版本: $VERSION"
echo "命名空间: $NAMESPACE"
echo "======================================"
echo ""

# 先标记阿里云镜像为本地基础镜像
docker tag $BASE_IMAGE openjdk:8-jre-alpine 2>/dev/null || true

# Blade 服务列表
BLADE_SERVICES=(
    "blade-admin"
    "blade-auth"
    "blade-develop"
    "blade-email"
    "blade-gateway"
    "blade-license"
    "blade-license-admin"
    "blade-log"
    "blade-message"
    "blade-resource"
    "blade-swagger"
    "blade-system"
)

# Trade 服务列表
TRADE_SERVICES=(
    "trade-activity"
    "trade-agent"
    "trade-core"
    "trade-crm"
    "trade-follow"
    "trade-listener"
    "trade-market"
    "trade-operation"
    "trade-payment"
    "trade-websocket"
)

# 构建单个服务的镜像
build_service() {
    local service_dir=$1
    local service_name=$2
    local jar_name="${service_name}.jar"
    
    if [ ! -f "$service_dir/target/$jar_name" ]; then
        echo "⚠️  跳过 $service_name: JAR 文件不存在"
        return
    fi
    
    echo "🔨 构建 $service_name..."
    
    # 创建临时 Dockerfile
    cat > "$service_dir/Dockerfile.tmp" <<EOF
FROM $BASE_IMAGE

MAINTAINER bladejava@qq.com

RUN mkdir -p /blade/$service_name

WORKDIR /blade/$service_name

EXPOSE 8080

ADD ./target/$jar_name ./app.jar

ENTRYPOINT ["java", "-Djava.security.egd=file:/dev/./urandom", "-jar", "app.jar"]

CMD ["--spring.profiles.active=test"]
EOF
    
    # 构建镜像
    docker build -f "$service_dir/Dockerfile.tmp" -t "$NAMESPACE/$service_name:$VERSION" "$service_dir"
    rm "$service_dir/Dockerfile.tmp"
    
    echo "✅ $service_name 构建完成"
    echo ""
}

# 构建 Blade 服务
echo "开始构建 Blade 服务..."
for service in "${BLADE_SERVICES[@]}"; do
    build_service "blade-service/$service" "$service"
done

# 构建 Trade 服务
echo "开始构建 Trade 服务..."
for service in "${TRADE_SERVICES[@]}"; do
    build_service "trade-service/$service" "$service"
done

# 构建数据源服务
echo "开始构建数据源服务..."
build_service "trade-datasource-jar/ds-mt5-jar" "ds-mt5"

echo ""
echo "======================================"
echo "✅ 所有镜像构建完成！"
echo "======================================"
echo ""
echo "查看已构建的镜像："
docker images | grep "$NAMESPACE"
