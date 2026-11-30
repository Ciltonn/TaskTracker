FROM gradle:8.14-jdk21 AS build
WORKDIR /app
COPY . .
RUN gradle :task-tracker-scheduler:bootJar --no-daemon
FROM eclipse-temurin:22-jre
WORKDIR /app
COPY --from=build /app/task-tracker-scheduler/build/libs/*.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]