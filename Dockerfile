# syntax=docker/dockerfile:1
FROM eclipse-temurin:25-jdk AS build
ARG SERVICE
WORKDIR /workspace
COPY common-persistence/ common-persistence/
COPY ${SERVICE}/ ${SERVICE}/
WORKDIR /workspace/${SERVICE}
RUN --mount=type=cache,id=tostinh-gradle,target=/root/.gradle,sharing=locked     chmod +x gradlew && ./gradlew --no-daemon --max-workers=2 bootJar testClasses     && cp build/libs/*-SNAPSHOT.jar /workspace/app.jar     && cp -a /root/.gradle /opt/gradle-home
ENV GRADLE_USER_HOME=/opt/gradle-home

# Run repository integration tests with TEST_DB_* supplied by Compose.
FROM build AS test
ENTRYPOINT ["./gradlew", "test", "--no-daemon", "--max-workers=2", "--console=plain"]

FROM eclipse-temurin:25-jre AS runtime
WORKDIR /app
RUN groupadd --gid 10001 app && useradd --uid 10001 --gid app --no-create-home app
COPY --from=build --chown=10001:10001 /workspace/app.jar /app/app.jar
USER 10001:10001
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
