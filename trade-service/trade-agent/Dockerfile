FROM bladex/alpine-java:openjdk8-openj9_cn_slim

MAINTAINER trade@gmail.com

RUN mkdir -p /trade/agent

WORKDIR /trade/agent

EXPOSE 1001

ADD ./target/trade-agent.jar ./app.jar

ENTRYPOINT ["java", "-Djava.security.egd=file:/dev/./urandom", "-jar", "app.jar"]

CMD ["--spring.profiles.active=test"]
