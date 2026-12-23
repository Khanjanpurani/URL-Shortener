# Use Java 21 runtime
FROM eclipse-temurin:21-jre

# Set working directory inside container
WORKDIR /app

# Copy executable Spring Boot jar
COPY target/Url-Shortener-1.0-SNAPSHOT.jar app.jar

# Application port
EXPOSE 8080

# Run Spring Boot application
ENTRYPOINT ["java", "-jar", "app.jar"]