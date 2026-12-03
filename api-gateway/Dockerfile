FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY target/*-1.0.0.jar app.jar
ENTRYPOINT ["java", "-Xms128m", "-Xmx384m", "-jar", "app.jar"]
