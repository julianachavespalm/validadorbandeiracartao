# Estágio 1: Compilação
FROM eclipse-temurin:21-jdk-jammy AS builder
WORKDIR /workspace

COPY pom.xml mvnw ./
COPY .mvn .mvn
COPY src src

RUN ./mvnw clean package -DskipTests

# Estágio 2: Runtime enxuto e seguro
FROM eclipse-temurin:21-jre-jammy

RUN groupadd --gid 10001 appuser && \
    useradd --uid 10001 --gid 10001 --create-home --shell /bin/bash appuser

WORKDIR /app

COPY --from=builder --chown=appuser:appuser /workspace/target/*.jar /app/app.jar

USER appuser

EXPOSE 8080 8081

ENTRYPOINT ["java", "-XX:+UseZGC", "-XX:+ZGenerational", "-jar", "/app/app.jar"]
