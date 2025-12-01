FROM bladex/alpine-java:openjdk8-openj9_cn_slim

MAINTAINER trade@163.com

RUN mkdir -p /trade/agent

WORKDIR /trade/agent

EXPOSE 1001
EXPOSE 10011

ENTRYPOINT ["java","-Djava.security.egd=file:/dev/./urandom","-jar","/data/trade-agent.jar"]

CMD ["--spring.profiles.active=test"]






