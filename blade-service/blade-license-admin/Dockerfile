FROM eclipse-temurin:17-jre-alpine

MAINTAINER bladejava@qq.com

RUN mkdir -p /blade/license-admin

WORKDIR /blade/license-admin

EXPOSE 19108

ADD ./target/blade-license-admin.jar ./app.jar

ENTRYPOINT ["java", "-Djava.security.egd=file:/dev/./urandom", "-jar", "app.jar"]

CMD ["--spring.profiles.active=test"]
