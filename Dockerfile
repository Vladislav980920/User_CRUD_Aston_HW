
FROM eclipse-temurin:17-jdk-jammy


WORKDIR /app


COPY pom.xml .


RUN apt-get update && apt-get install -y maven \
    && mvn dependency:go-offline \
    && apt-get remove -y maven \
    && rm -rf /var/lib/apt/lists/*


COPY src ./src


RUN mvn package -DskipTests


CMD ["java", "-cp", "target/classes", "org.example.MainApp"]

FROM openjdk:17-jdk-slim
WORKDIR /app
COPY target/user-management-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "app.jar"]

FROM openjdk:17-jdk-slim
WORKDIR /app
COPY target/config-server.jar app.jar
EXPOSE 8888
ENTRYPOINT ["java", "-jar", "app.jar"]

FROM openjdk:17-jdk-slim
WORKDIR /app
COPY target/discovery-server.jar app.jar
EXPOSE 8761
ENTRYPOINT ["java", "-jar", "app.jar"]

FROM openjdk:17-jdk-slim
WORKDIR /app
COPY target/api-gateway.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]

FROM openjdk:17-jdk-slim
WORKDIR /app
COPY target/notification-service.jar app.jar
EXPOSE 8083
ENTRYPOINT ["java", "-jar", "app.jar"]