# Use Java 17 runtime as the base image
FROM eclipse-temurin:17-jre

# Set working directory inside the container
WORKDIR /app

# Copy the Spring Boot executable JAR into the container
COPY target/*.jar app.jar

# Document the application port
EXPOSE 8084

# Start the Spring Boot application
ENTRYPOINT ["java", "-jar", "app.jar"]
