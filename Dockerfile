FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /src
COPY backend/pom.xml pom.xml
COPY backend/src src
RUN mvn -B -DskipTests package
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /src/target/helpdesk-0.0.1-SNAPSHOT.jar app.jar
USER 10001
CMD ["sh","-c","export SPRING_DATASOURCE_URL=jdbc:postgresql://${DATABASE_URL##*@}; exec java -XX:MaxRAMPercentage=60 -jar app.jar --server.port=${PORT:-8080}"]
