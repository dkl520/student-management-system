FROM eclipse-temurin:17-jre

LABEL authors="jarvanduan"
WORKDIR /app

ENV H2_DB_PATH=/app/data/student_db
RUN mkdir -p /app/data

COPY target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]
