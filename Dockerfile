# Use lightweight Java image
FROM eclipse-temurin:11-jre-alpine
# Set working directory inside container
WORKDIR /app
# Copy jar file into container
COPY target/springLearning-0.0.1-SNAPSHOT.jar app.jar
# Expose application port
EXPOSE 8081
# Run application
ENTRYPOINT ["java","-jar","app.jar"]
