FROM eclipse-temurin:21-jre
WORKDIR /app
EXPOSE 8080
COPY target/aws-demo-1.0.0.war app.war
ENTRYPOINT ["java", "-jar", "app.war"]
