# 官方2.4.1镜像仅提供amd64；只复制跨平台Java包，在本机架构JRE上运行。
FROM --platform=linux/amd64 xuxueli/xxl-job-admin:2.4.1 AS upstream
FROM eclipse-temurin:17-jre-alpine
COPY --from=upstream /app.jar /app.jar
ENV TZ=Asia/Shanghai
ENV JAVA_OPTS="-Xms128m -Xmx384m -XX:ActiveProcessorCount=2"
EXPOSE 8080
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app.jar $PARAMS"]
