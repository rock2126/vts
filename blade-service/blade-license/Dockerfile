FROM bladex/alpine-java:openjdk8-openj9_cn_slim

MAINTAINER bladejava@qq.com

RUN mkdir -p /blade/license

WORKDIR /blade/license

EXPOSE 19107

ADD ./classfinal.txt ./classfinal.txt
ADD ./target/blade-license-encrypted.jar ./app.jar

ENTRYPOINT ["java", "-javaagent:app.jar", "-Djava.security.egd=file:/dev/./urandom", "-jar", "app.jar"]

CMD ["--spring.profiles.active=test"]
