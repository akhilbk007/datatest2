FROM public.ecr.aws/docker/library/amazoncorretto:11-alpine-jdk AS build

RUN apk --no-cache add ca-certificates

RUN apk add bash
RUN apk add maven

WORKDIR /app
COPY . /app

RUN mvn clean package -Dmaven.test.skip

FROM public.ecr.aws/docker/library/amazoncorretto:11-alpine-jdk
RUN apk update && apk upgrade
COPY --from=build /etc/ssl/certs/ca-certificates.crt /etc/ssl/certs/
COPY --from=build /app/target/alivecor-0.0.1-SNAPSHOT.jar /app/

WORKDIR /app
EXPOSE 8080
ENTRYPOINT ["java", "-Djava.awt.headless=true", "-Dserver.port=8080", "-jar", "/app/alivecor-0.0.1-SNAPSHOT.jar", "com.alivecor.service.AlivecorApplication"]
