FROM --platform=linux/arm64 amazoncorretto:17-alpine
WORKDIR /app
COPY build/libs/TaskTracker-*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]