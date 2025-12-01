FROM bladex/alpine-java:openjdk8-openj9_cn_slim

MAINTAINER trade@gmail.com

RUN mkdir -p /trade/crm

WORKDIR /trade/crm

EXPOSE 6002

ADD ./target/trade-crm.jar ./app.jar

ENTRYPOINT ["java", "-Djava.security.egd=file:/dev/./urandom", "-jar", "app.jar"]

CMD ["--spring.profiles.active=test"]
