FROM registry.cn-hangzhou.aliyuncs.com/zhengqing/openjdk:8-jre-alpine

MAINTAINER stellux@example.com

RUN mkdir -p /blade/trade-market

WORKDIR /blade/trade-market

EXPOSE 8080

ADD ./target/trade-market.jar ./app.jar

ENTRYPOINT ["java", "-Djava.security.egd=file:/dev/./urandom", "-jar", "app.jar"]

CMD ["--spring.profiles.active=prod"]
