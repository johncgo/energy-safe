FROM maven:3.8.4-openjdk-17-slim AS build

WORKDIR /app

COPY pom.xml .

RUN mvn dependency:go-offline

COPY src /app/src

RUN mvn clean package -DskipTests

FROM openjdk:17-jdk-slim

WORKDIR /app

COPY --from=build /app/target/energy-safe-0.0.1-SNAPSHOT.jar /app/energy-safe.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "energy-safe.jar"]
