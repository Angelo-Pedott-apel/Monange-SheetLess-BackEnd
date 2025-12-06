# Multi-stage Dockerfile for Java Spring Boot Backend

# Stage 1: Build stage
FROM maven:3.9.6-eclipse-temurin-21-alpine AS builder

# Set working directory
WORKDIR /app

# Copy parent pom.xml first for dependency resolution
COPY pom.xml .

# Copy all module pom.xml files
COPY Domain/pom.xml ./Domain/
COPY Application/pom.xml ./Application/
COPY Infrastructure/pom.xml ./Infrastructure/
COPY Api/pom.xml ./Api/

# Download dependencies (this layer will be cached if pom.xml files don't change)
RUN mvn dependency:go-offline -B

# Copy all source code
COPY Domain/src ./Domain/src
COPY Application/src ./Application/src
COPY Infrastructure/src ./Infrastructure/src
COPY Api/src ./Api/src

# Build the application (skip tests for faster builds, run tests in CI/CD)
RUN mvn clean package -DskipTests -B

# Stage 2: Runtime stage
FROM eclipse-temurin:21-jre-alpine

# Install dumb-init and wget for health checks
RUN apk add --no-cache dumb-init wget

# Create a non-root user for security
RUN addgroup -S spring && adduser -S spring -G spring

# Set working directory
WORKDIR /app

# Copy the built JAR from builder stage
COPY --from=builder /app/Api/target/api-*.jar app.jar

# Change ownership to non-root user
RUN chown -R spring:spring /app

# Switch to non-root user
USER spring:spring

# Expose the application port
EXPOSE 8080

# Use dumb-init to handle signals properly
ENTRYPOINT ["dumb-init", "--"]

# Run the application with optimized JVM settings
CMD ["java", \
     "-XX:+UseContainerSupport", \
     "-XX:MaxRAMPercentage=75.0", \
     "-XX:InitialRAMPercentage=50.0", \
     "-XX:+OptimizeStringConcat", \
     "-XX:+UseStringDeduplication", \
     "-Djava.security.egd=file:/dev/./urandom", \
     "-Dspring.profiles.active=${ENVIRONMENT:-prod}", \
     "-jar", \
     "app.jar"]