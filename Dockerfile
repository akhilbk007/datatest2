#FROM adoptopenjdk/openjdk11:alpine-jre AS build
FROM amazoncorretto:11-alpine-jdk AS build

RUN apk --no-cache add ca-certificates

RUN apk add bash
RUN apk add maven
#RUN apk add openjdk11
#ENV JAVA_HOME=/usr/lib/jvm/java-11-openjdk

WORKDIR /app
COPY . /app

# export JAVA_HOME=/usr/lib/jvm/java-11-openjdk
RUN mvn clean package -Dmaven.test.skip

#FROM adoptopenjdk/openjdk11:alpine-jre
FROM amazoncorretto:11-alpine-jdk
COPY --from=build /etc/ssl/certs/ca-certificates.crt /etc/ssl/certs/
COPY --from=build /app/target/alivecor-0.0.1-SNAPSHOT.jar /app/

WORKDIR /app
EXPOSE 8080
ENTRYPOINT ["java", "-Djava.awt.headless=true", "-Dserver.port=8080", "-jar", "/app/alivecor-0.0.1-SNAPSHOT.jar", "com.alivecor.service.AlivecorApplication"]
