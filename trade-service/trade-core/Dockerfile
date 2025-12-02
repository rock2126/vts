FROM registry.cn-hangzhou.aliyuncs.com/zhengqing/openjdk:8-jre-alpine

MAINTAINER stellux@example.com

RUN mkdir -p /blade/trade-core

WORKDIR /blade/trade-core

EXPOSE 8080

ADD ./target/trade-core.jar ./app.jar

ENTRYPOINT ["java", "-Djava.security.egd=file:/dev/./urandom", "-jar", "app.jar"]

CMD ["--spring.profiles.active=prod"]
