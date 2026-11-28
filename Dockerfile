# ---------- Build stage ----------
FROM eclipse-temurin:21-jdk AS build

WORKDIR /app

# Copy Maven wrapper and pom first (for layer caching)
COPY mvnw mvnw.cmd pom.xml ./
COPY .mvn .mvn

# Make mvnw executable
RUN chmod +x mvnw

# Download dependencies (cached unless pom changes)
RUN ./mvnw dependency:go-offline -B

# Copy source and build
COPY src src
RUN ./mvnw clean package -DskipTests -B

# ---------- Runtime stage ----------
FROM eclipse-temurin:21-jre

WORKDIR /app

# Copy the built jar from the build stage
COPY --from=build /app/target/UnifiedAPI-0.0.1-SNAPSHOT.jar app.jar

# Render injects PORT env var; expose for clarity
EXPOSE 8080

# JVM tuning for low-memory containers (Render free tier = 512 MB)
ENV JAVA_OPTS="-Xms256m -Xmx400m -XX:+UseContainerSupport"

ENTRYPOINT java $JAVA_OPTS -jar app.jar


