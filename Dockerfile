# syntax=docker/dockerfile:1
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q dependency:go-offline
COPY src ./src
RUN mvn -q -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/media-game-collection-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENV SPRING_DATASOURCE_URL="jdbc:mysql://mysql:3306/media_game_collection?useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=utf8"
ENV SPRING_DATASOURCE_USERNAME=root
ENTRYPOINT ["java", "-jar", "app.jar"]
