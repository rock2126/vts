FROM bladex/alpine-java:openjdk8-openj9_cn_slim

MAINTAINER trade@gmail.com

RUN mkdir -p /trade/listener

WORKDIR /trade/listener

EXPOSE 6005

ADD ./target/trade-listener.jar ./app.jar

ENTRYPOINT ["java", "-Djava.security.egd=file:/dev/./urandom", "-jar", "app.jar"]

CMD ["--spring.profiles.active=test"]
