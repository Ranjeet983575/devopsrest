# aws-demo

A small Spring Boot REST API for learning how to package and deploy a Java application on AWS EC2. It uses Java 21, Maven, Spring MVC, and Spring Boot Actuator. It does not require a database or external services. Docker is optional.

## Prerequisites

- Java Development Kit (JDK) 21 or newer
- Apache Maven 3.6.3 or newer
- For EC2 deployment: a Linux EC2 instance with Java 21 installed and a security group that permits inbound TCP traffic on port 8080
- For container deployment: Docker

Check the local tools with:

```bash
java -version
mvn -version
```

## Project structure

```text
src/main/java/com/example/awsdemo/
├── AwsDemoApplication.java       # Spring Boot entry point
├── controller/ApiController.java # HTTP routes
├── dto/                          # JSON response records
└── service/ApiService.java       # Response data/business logic
src/main/resources/application.properties
src/test/java/com/example/awsdemo/
├── controller/ApiControllerTest.java
└── service/ApiServiceTest.java
pom.xml
```

## Run locally

From the project root, start the app with Maven:

```bash
mvn spring-boot:run
```

The server listens on port 8080. Spring Boot prints startup information in the console.

## Explore and test with Swagger UI

With the application running, open [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html). Swagger UI lists the `/api/hello`, `/api/health`, and `/api/info` endpoints. Select an endpoint, choose **Try it out**, then **Execute** to send a request and inspect its response.

The generated OpenAPI JSON is available at `http://localhost:8080/v3/api-docs`.

## Test the APIs

Use `localhost` on your development machine:

```bash
curl http://localhost:8080/api/hello
curl http://localhost:8080/api/health
curl http://localhost:8080/api/info
```

The endpoints return:

```json
{"message":"Hello from Spring Boot running on AWS EC2!","application":"aws-demo","status":"SUCCESS"}
{"status":"UP","application":"aws-demo"}
{"application":"aws-demo","version":"1.0.0","javaVersion":"21"}
```

Actuator endpoints are also available at `/actuator/health` and `/actuator/info`:

```bash
curl http://localhost:8080/actuator/health
curl http://localhost:8080/actuator/info
```

## Run unit and controller tests

```bash
mvn clean test
```

## Build the WAR

```bash
mvn clean package
```

The WAR is created at `target/aws-demo-1.0.0.war`.

## Deploy to external Tomcat

```bash
cp target/aws-demo-1.0.0.war "$CATALINA_HOME/webapps/aws-demo.war"
```

The server must use Java 21 and a Tomcat 11 release compatible with Spring Boot 4. Tomcat deploys this WAR under the `/aws-demo` context path by default, so check the endpoint at:

```bash
curl http://localhost:8080/aws-demo/api/hello
```

## Run the WAR directly

Spring Boot also makes the WAR executable with its embedded server:

```bash
java -jar target/aws-demo-1.0.0.war
```

In this mode, the application listens on port 8080 and endpoints are available at `/api/hello`, `/api/health`, and `/api/info`.

## Run with Docker

Build the WAR, then build and run the image from the project root:

```bash
mvn clean package
docker build -t aws-demo:1.0.0 .
docker run --rm -p 8080:8080 aws-demo:1.0.0
```

The Docker image uses a Java 21 runtime and runs `target/aws-demo-1.0.0.war` with its embedded server.

## Publish with GitHub Actions

The **Build and publish Docker image** workflow runs on pushes to `develop` or `main` and can also be started manually from the repository's **Actions** tab. It runs the Maven test cases, packages the application, builds the Docker image, and checks `/api/health` in a running container before publishing. To enable publishing, add the repository secrets `DOCKERHUB_USERNAME` and `DOCKERHUB_TOKEN` (a Docker Hub access token). On success, the workflow pushes `aws-demo` to Docker Hub with `latest` and the short commit SHA as tags.

## Stop the application

When running in the foreground, press `Ctrl+C` in the terminal. If it was started in the background, find its process and stop it:

```bash
ps -ef | grep '[a]ws-demo-1.0.0.war'
kill <PROCESS_ID>
```
