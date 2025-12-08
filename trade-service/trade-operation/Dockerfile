FROM registry.cn-hangzhou.aliyuncs.com/zhengqing/openjdk:8-jre-alpine
LABEL maintainer="stellux-team"
LABEL service="trade-operation"

WORKDIR /app

# 复制 JAR 文件
COPY target/trade-operation.jar /app/app.jar

# 设置时区
ENV TZ=Asia/Shanghai
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

# JVM 参数
ENV JAVA_OPTS="-Xms512m -Xmx1024m -XX:+UseG1GC -XX:MaxGCPauseMillis=200"

# 暴露端口
EXPOSE 9008

# 启动命令
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/app.jar"]
