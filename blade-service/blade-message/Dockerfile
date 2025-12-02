FROM registry.cn-hangzhou.aliyuncs.com/zhengqing/openjdk:8-jre-alpine

MAINTAINER stellux@example.com

RUN mkdir -p /blade/blade-message

WORKDIR /blade/blade-message

EXPOSE 8080

ADD ./target/blade-message.jar ./app.jar

ENTRYPOINT ["java", "-Djava.security.egd=file:/dev/./urandom", "-jar", "app.jar"]

CMD ["--spring.profiles.active=prod"]
