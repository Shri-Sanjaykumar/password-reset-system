# Use a lightweight JRE base image
FROM eclipse-temurin:17-jre-alpine

# Set the working directory
WORKDIR /app

# Copy the compiled jar from target directory
COPY target/password-reset-system-1.0.jar app.jar

# Run the app
ENTRYPOINT ["java", "-cp", "app.jar", "App"]

# Expose port
EXPOSE 8080
