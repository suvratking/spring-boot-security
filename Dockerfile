FROM ubuntu:latest
LABEL authors="suvratakumarhada"

FROM openjdk:17
EXPOSE 8080
ADD target/spring-boot-security.jar spring-boot-security.jar
ENTRYPOINT ["java","-jar","/spring-boot-security.jar"]

ENTRYPOINT ["top", "-b"]