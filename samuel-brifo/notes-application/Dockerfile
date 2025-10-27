FROM openjdk:21-jdk-slim
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package
COPY target/*.jar notes-application.jar
EXPOSE 8088
ENTRYPOINT ["java", "-jar", "notes-application.jar"]