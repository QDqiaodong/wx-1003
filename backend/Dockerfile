ARG DOCKER_REGISTRY=docker.io

FROM ${DOCKER_REGISTRY}/maven:3.9.6-eclipse-temurin-17 AS builder

WORKDIR /app

COPY pom.xml .

RUN mvn clean dependency:go-offline -DskipTests -q

COPY src ./src

RUN mvn clean package -DskipTests -q

FROM ${DOCKER_REGISTRY}/amazoncorretto:17-alpine3.18-jdk

WORKDIR /app

COPY --from=builder /app/target/charging-pile-system-1.0.0.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]