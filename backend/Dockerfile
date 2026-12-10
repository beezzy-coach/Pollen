# Image de développement de l'API : compile avec Maven, puis lance le jar.
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn -q -B dependency:go-offline
COPY src src
RUN mvn -q -B package -DskipTests

FROM eclipse-temurin:21-jre
WORKDIR /app
RUN useradd --system pollen
COPY --from=build /app/target/pollen-api-*.jar app.jar
USER pollen
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
