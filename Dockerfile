#  React 빌드
FROM node:22-alpine AS frontend-build
WORKDIR /app/frontend

COPY frontend/package*.json ./
RUN npm ci

COPY frontend/ ./
RUN npm run build

#  Spring Boot 빌드
FROM gradle:8.14.3-jdk21 AS build
WORKDIR /app

COPY build.gradle settings.gradle ./
COPY src src

RUN rm -rf src/main/resources/static

COPY --from=frontend-build /app/src/main/resources/static/ ./src/main/resources/static/

RUN gradle bootJar --no-daemon

#  Spring Boot 실행
FROM eclipse-temurin:21-jre
WORKDIR /app

COPY --from=build /app/build/libs/cote-review-0.1.0.jar app.jar

EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]