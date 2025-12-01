FROM bladex/alpine-java:openjdk8-openj9_cn_slim

MAINTAINER trade@163.com

RUN mkdir -p /trade/payment

WORKDIR /trade/payment

EXPOSE 1702

ENTRYPOINT ["java","-Djava.security.egd=file:/dev/./urandom","-jar","/data/trade-payment.jar"]

CMD ["--spring.profiles.active=test"]






