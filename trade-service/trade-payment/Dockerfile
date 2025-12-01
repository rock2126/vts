FROM bladex/alpine-java:openjdk8-openj9_cn_slim

MAINTAINER trade@gmail.com

RUN mkdir -p /trade/payment

WORKDIR /trade/payment

EXPOSE 6008

ADD ./target/trade-payment.jar ./app.jar

ENTRYPOINT ["java", "-Djava.security.egd=file:/dev/./urandom", "-jar", "app.jar"]

CMD ["--spring.profiles.active=test"]
