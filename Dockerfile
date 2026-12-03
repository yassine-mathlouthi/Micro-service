FROM eclipse-temurin:21-jre
WORKDIR /app
COPY *-SNAPSHOT.jar app.jar
USER 10001
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=65", "-jar", "/app/app.jar"]
