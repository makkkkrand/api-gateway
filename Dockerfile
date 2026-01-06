# Base image
FROM openjdk:17-jdk-slim

# Set working directory
WORKDIR /app

# Copy built jar (replace with your service jar name)
COPY target/*.jar app.jar

# Expose port (customize per service)
EXPOSE 8080

# Run the service
ENTRYPOINT ["java", "-jar", "app.jar"]