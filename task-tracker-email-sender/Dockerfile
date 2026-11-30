FROM gradle:8.14-jdk21 AS build
WORKDIR /app
COPY . .
RUN gradle :task-tracker-email-sender:bootJar --no-daemon
FROM eclipse-temurin:22-jre
WORKDIR /app
COPY --from=build /app/task-tracker-email-sender/build/libs/*.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]