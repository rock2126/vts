#!/bin/bash

# 构建并推送 Docker 镜像到 GCP Artifact Registry
set -e

# 配置
PROJECT_ID="stellux-platform"
REGION="us-central1"
REPOSITORY="stellux"
BASE_IMAGE="registry.cn-hangzhou.aliyuncs.com/zhengqing/openjdk:8-jre-alpine"
VERSION="latest"
IMAGE_PREFIX="${REGION}-docker.pkg.dev/${PROJECT_ID}/${REPOSITORY}"

echo "======================================"
echo "构建 Stellux Docker 镜像并推送到 GCE"
echo "项目: $PROJECT_ID"
echo "仓库: $IMAGE_PREFIX"
echo "版本: $VERSION"
echo "======================================"
echo ""

# 检查是否已构建项目
if [ ! -d "blade-service/blade-gateway/target" ]; then
    echo "❌ 未找到编译后的文件，请先运行: mvn clean package -DskipTests"
    exit 1
fi

# Blade 服务列表
BLADE_SERVICES=(
    "blade-admin"
    "blade-auth"
    "blade-gateway"
    "blade-log"
    "blade-resource"
    "blade-system"
    "blade-email"
    "blade-message"
    "blade-swagger"
)

# Trade 服务列表
TRADE_SERVICES=(
    "trade-core"
    "trade-crm"
    "trade-market"
    "trade-websocket"
    "trade-listener"
    "trade-follow"
    "trade-operation"
    "trade-payment"
)

# 构建并推送单个服务
build_and_push() {
    local service_dir=$1
    local service_name=$2
    local jar_name="${service_name}.jar"
    local image_name="${IMAGE_PREFIX}/${service_name}:${VERSION}"
    
    if [ ! -f "$service_dir/target/$jar_name" ]; then
        echo "⚠️  跳过 $service_name: JAR 文件不存在"
        return
    fi
    
    echo "🔨 构建 $service_name..."
    
    # 创建临时 Dockerfile
    cat > "$service_dir/Dockerfile" <<EOF
FROM ${BASE_IMAGE}

MAINTAINER stellux@example.com

RUN mkdir -p /blade/${service_name}

WORKDIR /blade/${service_name}

EXPOSE 8080

ADD ./target/${jar_name} ./app.jar

ENTRYPOINT ["java", "-Djava.security.egd=file:/dev/./urandom", "-jar", "app.jar"]

CMD ["--spring.profiles.active=prod"]
EOF
    
    # 构建镜像
    docker build -t "$image_name" "$service_dir"
    
    # 推送到 Artifact Registry
    echo "📤 推送 $service_name 到 Artifact Registry..."
    docker push "$image_name"
    
    echo "✅ $service_name 完成"
    echo ""
}

# 构建 Nacos 镜像 (稍后在 GCE 上直接拉取)
echo "⏭️  跳过 Nacos 镜像(将在 GCE 上直接使用)"
echo ""

# 构建 Blade 服务
echo "开始构建 Blade 服务..."
for service in "${BLADE_SERVICES[@]}"; do
    build_and_push "blade-service/$service" "$service"
done

# 构建 Trade 服务
echo "开始构建 Trade 服务..."
for service in "${TRADE_SERVICES[@]}"; do
    build_and_push "trade-service/$service" "$service"
done

echo "======================================"
echo "✅ 所有镜像构建并推送完成!"
echo "======================================"
echo ""
echo "构建的镜像："
echo "  - ${IMAGE_PREFIX}/nacos:${VERSION}"
for service in "${BLADE_SERVICES[@]}"; do
    echo "  - ${IMAGE_PREFIX}/${service}:${VERSION}"
done
for service in "${TRADE_SERVICES[@]}"; do
    echo "  - ${IMAGE_PREFIX}/${service}:${VERSION}"
done
