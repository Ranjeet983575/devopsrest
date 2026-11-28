FROM eclipse-temurin:25-jre
WORKDIR /app
EXPOSE 8080
COPY target/aws-demo-1.0.0.jar app.jar
ENTRYPOINT ["java", "-jar", "app.jar"]
