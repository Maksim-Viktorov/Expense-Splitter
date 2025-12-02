# Stage 1: Build backend (optional if already built in CI)
FROM eclipse-temurin:21-jdk AS build-backend
WORKDIR /app
COPY backend/getrich/pom.xml pom.xml
COPY backend/getrich/src src
RUN ./mvnw clean package -DskipTests

# Stage 2: Build final image
FROM eclipse-temurin:21-jre
WORKDIR /app

# Copy backend JAR
COPY backend/getrich/target/getrich-0.0.1-SNAPSHOT.jar app.jar

# Copy frontend static files into Spring Boot resources
COPY frontend/react-app/dist /frontend

# Optional: Spring Boot serves frontend under /frontend
ENV JAVA_OPTS=""

EXPOSE 8080
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]