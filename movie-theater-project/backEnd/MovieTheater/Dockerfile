# === Build stage ===
FROM maven:3.9-eclipse-temurin-21-alpine AS build
WORKDIR /app

# Cache dependencies
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Build application
COPY src ./src
RUN mvn clean package -Dmaven.test.skip=true -B

# === Runtime stage ===
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

COPY --from=build /app/target/*.jar app.jar

EXPOSE 6868

ENTRYPOINT ["java", "-jar", "app.jar", "--server.port=6868"]
