FROM maven:3.9.9-eclipse-temurin-21 AS build
WORKDIR /workspace
COPY pom.xml .
COPY src ./src
RUN mvn -DskipTests package

FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /workspace/target/bytebharat-banking-0.1.0.jar app.jar
USER 10001:10001
CMD ["java", "-jar", "app.jar"]
