FROM openjdk:21-jdk

WORKDIR /app

COPY build/libs/task-service-0.0.1-SNAPSHOT.jar /app/task-service.jar
COPY .env.local /app/.env.local

ENTRYPOINT ["java", "-jar", "task-service.jar"]