# ---- build stage: builds this module and its 'common' dependency from the whole repo ----
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY . .
RUN mvn -q -pl enrichment -am -DskipTests clean package

# ---- run stage ----
FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=build /app/enrichment/target/*.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
