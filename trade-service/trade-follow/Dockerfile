FROM bladex/alpine-java:openjdk8-openj9_cn_slim

MAINTAINER trade@gmail.com

RUN mkdir -p /trade/follow

WORKDIR /trade/follow

EXPOSE 6006

ADD ./target/trade-follow.jar ./app.jar

ENTRYPOINT ["java", "-Djava.security.egd=file:/dev/./urandom", "-jar", "app.jar"]

CMD ["--spring.profiles.active=test"]
