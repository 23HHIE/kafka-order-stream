FROM eclipse-temurin:21-jre
WORKDIR /app
COPY target/analytics-consumer-0.0.1-SNAPSHOT.jar app.jar
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
