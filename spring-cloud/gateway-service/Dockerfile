# Étape 1 : compilation Maven
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /build
COPY pom.xml .
COPY src ./src
RUN mvn -B -q -DskipTests package

# Étape 2 : image d'exécution
FROM eclipse-temurin:21-jre
WORKDIR /application
COPY --from=build /build/target/*.jar app.jar
EXPOSE 9000
ENTRYPOINT ["java", "-jar", "app.jar"]