# --- Etapa 1: Compilación ---
FROM gradle:9-jdk25 AS build
WORKDIR /app

COPY gradlew settings.gradle build.gradle ./
COPY gradle ./gradle
RUN chmod +x ./gradlew && ./gradlew dependencies --no-daemon

COPY src ./src
RUN ./gradlew bootJar -x test --no-daemon

# --- Etapa 2: Ejecución ---
FROM eclipse-temurin:25-jre-alpine
WORKDIR /app

# Usuario no-root para mayor seguridad en contenedor
RUN addgroup -S spring && adduser -S spring -G spring
USER spring:spring

COPY --from=build /app/build/libs/*.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app/app.jar"]