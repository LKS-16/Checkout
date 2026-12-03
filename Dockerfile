
FROM maven:3.9.16-eclipse-temurin-21 AS build

WORKDIR /app

COPY pedidos/pom.xml .

RUN mvn -B dependency:go-offline

COPY pedidos/src ./src

RUN mvn -B clean package -DskipTests

FROM eclipse-temurin:21-jre

WORKDIR /app

COPY --from=build /app/target/*.jar app.jar

EXPOSE 8006

ENTRYPOINT ["java", "-jar", "app.jar"]
