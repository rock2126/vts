FROM registry.cn-hangzhou.aliyuncs.com/zhengqing/openjdk:8-jre-alpine
LABEL maintainer="stellux-team"
LABEL service="ds-mt5"

WORKDIR /app

# 复制 JAR 文件
COPY target/ds-mt5-jar.jar /app/app.jar

# 设置时区
ENV TZ=Asia/Shanghai
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

# JVM 参数
ENV JAVA_OPTS="-Xms256m -Xmx512m -XX:+UseG1GC -XX:MaxGCPauseMillis=200"

# 暴露端口
EXPOSE 8205

# 启动命令
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/app.jar"]
