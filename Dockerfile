FROM maven:3.9.9-eclipse-temurin-21 AS build
LABEL authors="macear"

WORKDIR /app

COPY pom.xml .
COPY src ./src

RUN mvn clean package -DskipTests

FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

RUN addgroup -S app && adduser -S app -G app

COPY --from=build /app/target/*.jar app.jar

USER app

EXPOSE 8000

ENTRYPOINT ["java", "-jar", "app.jar"]