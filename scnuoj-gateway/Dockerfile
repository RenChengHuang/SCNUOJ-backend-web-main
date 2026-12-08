FROM openjdk:17

MAINTAINER LJCzzzzZ

WORKDIR /w

COPY target/scnuoj-gateway-1.0.0.jar /w/scnuoj-gateway.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "scnuoj-gateway.jar"]

