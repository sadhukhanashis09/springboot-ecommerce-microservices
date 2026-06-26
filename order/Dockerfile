# Use official OpenJDK image
FROM amazoncorretto:21


# Set working directory
WORKDIR /app

# Copy JAR file into container
COPY target/*.jar app.jar

# Expose port (same as your Spring Boot server.port)
EXPOSE 8084

# Run the application
ENTRYPOINT ["java", "-jar", "app.jar"]