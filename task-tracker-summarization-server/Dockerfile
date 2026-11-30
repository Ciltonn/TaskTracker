FROM gradle:8.14-jdk21 AS build
WORKDIR /app
COPY . .
RUN gradle :task-tracker-summarization-server:bootJar --no-daemon
FROM eclipse-temurin:22-jre
WORKDIR /app
COPY --from=build /app/task-tracker-summarization-server/build/libs/*.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]