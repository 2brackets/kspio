FROM node:20-alpine AS web-builder
WORKDIR /app/web
COPY web/package*.json .
RUN npm install
COPY web .
RUN npm run build

FROM maven:3.9-eclipse-temurin-21 AS core-builder
WORKDIR /app

COPY core ./core
WORKDIR /app/core

COPY --from=web-builder /app/web/dist ../core/src/main/resources/static

RUN mvn dependency:go-offline
RUN mvn clean package -DskipTests

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=core-builder /app/core/target/*.jar app.jar

EXPOSE 8080

CMD ["java", "-jar", "app.jar"]
