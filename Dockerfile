# syntax=docker/dockerfile:1.7

FROM maven:3.9.11-eclipse-temurin-25-noble AS build

ARG SERVICE_MODULE
WORKDIR /workspace

COPY ${SERVICE_MODULE}/.mvn/ .mvn/
COPY ${SERVICE_MODULE}/mvnw ./mvnw
COPY ${SERVICE_MODULE}/pom.xml ./pom.xml
COPY ${SERVICE_MODULE}/src/ ./src/

RUN chmod +x ./mvnw \
    && ./mvnw -B -ntp -DskipTests package \
    && jar_file="$(find target -maxdepth 1 -type f -name '*.jar' ! -name '*.original' -print -quit)" \
    && test -n "$jar_file" \
    && cp "$jar_file" /workspace/app.jar

FROM eclipse-temurin:25-jre-noble

WORKDIR /app
COPY --from=build --chown=10001:10001 /workspace/app.jar /app/app.jar

USER 10001:10001
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
