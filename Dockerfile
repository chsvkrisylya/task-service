FROM openjdk:21-jdk

WORKDIR /app

COPY build/libs/task-service-0.0.1-SNAPSHOT.jar /app/task-service.jar

ENTRYPOINT ["java", "-jar", "task-service.jar"]