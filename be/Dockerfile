# Stage 1: Build
FROM gradle:8.12-jdk21 AS builder

WORKDIR /app

COPY gradlew gradlew.bat settings.gradle build.gradle ./
COPY gradle ./gradle
RUN chmod +x ./gradlew
RUN ./gradlew dependencies --no-daemon || true

COPY src ./src
RUN chmod +x ./gradlew
RUN ./gradlew bootJar --no-daemon -x test

# Stage 2: Run
FROM eclipse-temurin:21-jre-alpine

RUN addgroup -S appgroup && adduser -S appuser -G appgroup

WORKDIR /app

COPY --from=builder /app/build/libs/*.jar app.jar

RUN chown appuser:appgroup app.jar

USER appuser

ARG DB_PASSWORD
ARG JWT_SECRET_KEY
ARG REDIS_PASSWORD
ARG SSAFY_API_KEY
ARG GMS_API_KEY

ENV DB_PASSWORD=${DB_PASSWORD}
ENV JWT_SECRET_KEY=${JWT_SECRET_KEY}
ENV REDIS_PASSWORD=${REDIS_PASSWORD}
ENV SSAFY_API_KEY=${SSAFY_API_KEY}
ENV GMS_API_KEY=${GMS_API_KEY}

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
