FROM gradle:8.14-jdk21 AS build
WORKDIR /app
COPY . .
RUN gradle :task-tracker-backend:bootJar --no-daemon
FROM eclipse-temurin:22-jre
WORKDIR /app
COPY --from=build /app/task-tracker-backend/build/libs/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]