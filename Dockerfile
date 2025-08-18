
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