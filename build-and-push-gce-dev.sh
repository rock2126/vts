#!/bin/bash
set -e

# 配置
PROJECT_ID="stellux-dev-202512"
REGISTRY="gcr.io"
BASE_IMAGE="registry.cn-hangzhou.aliyuncs.com/zhengqing/openjdk:8-jre-alpine"

echo "======================================"
echo "Building Stellux Docker Images"
echo "Project: $PROJECT_ID"
echo "Registry: $REGISTRY"
echo "======================================"

# 认证 GCR
echo "Authenticating with GCR..."
gcloud auth configure-docker gcr.io

# Blade 服务列表
BLADE_SERVICES=(
    "blade-gateway:8000"
    "blade-auth:8100"
    "blade-admin:7002"
    "blade-system:8010"
    "blade-resource:8012"
    "blade-log:8030"
    "blade-develop:8020"
    "blade-swagger:8021"
    "blade-message:8022"
    "blade-email:8023"
)

# Trade 服务列表
TRADE_SERVICES=(
    "trade-core:9001"
    "trade-market:9002"
    "trade-websocket:9003"
    "trade-payment:9004"
    "trade-agent:9005"
    "trade-crm:9006"
    "trade-follow:9007"
    "trade-operation:9008"
    "trade-listener:9009"
    "trade-activity:9010"
)

build_service() {
    local service_path=$1
    local service_name=$2
    local port=$3
    
    echo ""
    echo "----------------------------------------"
    echo "Building: $service_name"
    echo "----------------------------------------"
    
    cd "$service_path"
    
    # 检查 JAR 文件
    JAR_FILE=$(find target -name "*.jar" -not -name "*-sources.jar" | head -n 1)
    
    if [ -z "$JAR_FILE" ]; then
        echo "❌ JAR file not found for $service_name, skipping..."
        cd - > /dev/null
        return 1
    fi
    
    echo "Found JAR: $JAR_FILE"
    
    # 创建 Dockerfile
    cat > Dockerfile <<EOF
FROM $BASE_IMAGE
LABEL maintainer="stellux-team"
LABEL service="$service_name"

WORKDIR /app

# 复制 JAR 文件
COPY $JAR_FILE /app/app.jar

# 设置时区
ENV TZ=Asia/Shanghai
RUN ln -snf /usr/share/zoneinfo/\$TZ /etc/localtime && echo \$TZ > /etc/timezone

# JVM 参数
ENV JAVA_OPTS="-Xms512m -Xmx1024m -XX:+UseG1GC -XX:MaxGCPauseMillis=200"

# 暴露端口
EXPOSE $port

# 启动命令
ENTRYPOINT ["sh", "-c", "java \$JAVA_OPTS -jar /app/app.jar"]
EOF
    
    # 构建镜像
    IMAGE_NAME="$REGISTRY/$PROJECT_ID/$service_name"
    
    echo "Building image: $IMAGE_NAME:latest"
    docker build --platform linux/amd64 -t "$IMAGE_NAME:latest" .
    
    # 推送镜像
    echo "Pushing image: $IMAGE_NAME:latest"
    docker push "$IMAGE_NAME:latest"
    
    echo "✅ $service_name built and pushed successfully"
    
    cd - > /dev/null
}

# 构建 Blade 服务
echo ""
echo "======================================"
echo "Building Blade Services"
echo "======================================"

for service_info in "${BLADE_SERVICES[@]}"; do
    IFS=':' read -r service port <<< "$service_info"
    build_service "blade-service/$service" "$service" "$port" || true
done

# 构建 Trade 服务
echo ""
echo "======================================"
echo "Building Trade Services"
echo "======================================"

for service_info in "${TRADE_SERVICES[@]}"; do
    IFS=':' read -r service port <<< "$service_info"
    build_service "trade-service/$service" "$service" "$port" || true
done

echo ""
echo "======================================"
echo "✅ All images built and pushed!"
echo "======================================"
echo ""
echo "To deploy, run:"
echo "  gcloud compute scp docker-compose-full.yml stellux-main:~/docker-compose.yml --zone=asia-east1-b"
echo "  gcloud compute ssh stellux-main --zone=asia-east1-b --command='docker-compose up -d'"
