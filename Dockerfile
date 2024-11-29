FROM ubuntu:latest
LABEL authors="suvratakumarhada"

FROM openjdk:17
EXPOSE 8080
WORKDIR /app
COPY /target/spring-boot-security.jar /app
ENTRYPOINT ["java","-jar","/app/spring-boot-security.jar"]