ARG SERVICE_MODULE

FROM maven:3.9.11-eclipse-temurin-21 AS build
ARG SERVICE_MODULE
WORKDIR /workspace
COPY . .
RUN mvn -B -ntp -pl ${SERVICE_MODULE} -am -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app
ARG SERVICE_MODULE
COPY --from=build /workspace/${SERVICE_MODULE}/target/${SERVICE_MODULE}-1.0.0-SNAPSHOT.jar /app/app.jar
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75.0", "-jar", "/app/app.jar"]
