# aws-demo

A small Spring Boot REST API for learning how to package and deploy a Java application on AWS EC2. It uses Java 21, Maven, Spring MVC, Spring Data JPA, and PostgreSQL. Docker is optional.

## Practice document

[Open the practice document](https://docs.google.com/document/d/1du_4GHQJEfTs4MmE2Ds-LWLQ4Y6SgLuilIWFOn13pmY/edit?usp=sharing)

## Prerequisites

- Java Development Kit (JDK) 21 or newer
- Apache Maven 3.6.3 or newer
- PostgreSQL running locally on port 5432, with a database named `postgres` and a `postgres` user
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
├── controller/
│   ├── ApiController.java        # API routes
│   └── TodoController.java       # Todo routes
├── dto/                          # API and todo request/response types
├── entity/                       # Todo persistence model
├── repository/                   # Todo database access
└── service/
    ├── ApiService.java           # Response data/business logic
    └── TodoService.java          # Todo business logic
src/main/resources/
├── application.yml               # Shared settings and default profile
├── application-local.yml
├── application-dev.yml
├── application-stg.yml
└── application-prod.yml
local.property.yml                # Local database credentials (git-ignored)
global-bundle.pem                 # AWS RDS CA bundle (git-ignored)
src/test/java/com/example/awsdemo/
├── controller/
│   ├── ApiControllerTest.java
│   └── TodoControllerTest.java
└── service/
    ├── ApiServiceTest.java
    └── TodoServiceTest.java
pom.xml
```

## Configure database profiles

The application defaults to the `local` profile. It reads local PostgreSQL settings from the root-level `local.property.yml`, which is excluded from Git. The default local URL is `jdbc:postgresql://localhost:5432/postgres`; set the `DB_PASSWORD` environment variable before running the app if your local PostgreSQL user requires a password. The previous RDS settings are commented out in the local-only config file.

The `dev`, `stg`, and `prod` profiles read `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` from the environment. Set `SPRING_PROFILES_ACTIVE` to the required profile in each environment; do not use the local profile for deployed environments. The Elastic Beanstalk deployment workflow selects `prod`; configure the three database environment variables in Elastic Beanstalk before deploying.

## Run locally

From the project root, start the app with Maven:

```bash
mvn spring-boot:run
```

You can select a profile explicitly, for example:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

The server listens on port 8080. Spring Boot prints startup information in the console.

## Explore and test with Swagger UI

With the application running, open [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html). Swagger UI lists the hello, health, info, and todo endpoints. Select an endpoint, choose **Try it out**, then **Execute** to send a request and inspect its response.

The generated OpenAPI JSON is available at `http://localhost:8080/v3/api-docs`.

## API endpoints

Use `localhost` on your development machine. The API endpoints are:

| Method | Path | Description |
| --- | --- | --- |
| `GET` | `/api/hello` | Welcome message |
| `GET` | `/api/health` | Application health |
| `GET` | `/api/info` | Application and Java version |
| `GET` | `/api/todos` | List todos |
| `GET` | `/api/todos/{id}` | Get a todo |
| `POST` | `/api/todos` | Create a todo |
| `PUT` | `/api/todos/{id}` | Replace a todo's fields |
| `DELETE` | `/api/todos/{id}` | Delete a todo |

The hello, health, and info endpoints return:

```json
{"message":"Hello from Spring Boot running on AWS EC2!","application":"aws-demo","status":"SUCCESS"}
{"status":"UP","application":"aws-demo"}
{"application":"aws-demo","version":"1.0.0","javaVersion":"21"}
```

### Todo examples

Create a todo (returns `201 Created`). `imageUrl` is optional and nullable; it can hold a URL such as a future AWS presigned URL. The API stores the URL only and does not upload image files.

```bash
curl -i -X POST http://localhost:8080/api/todos \
  -H 'Content-Type: application/json' \
  -d '{"title":"Practice Java","description":"Build a REST API","imageUrl":null}'
```

The response contains the generated ID and starts with `completed: false`:

```json
{"id":1,"title":"Practice Java","description":"Build a REST API","completed":false,"imageUrl":null}
```

List todos with `curl http://localhost:8080/api/todos`, or retrieve one with `curl http://localhost:8080/api/todos/1`.

Update a todo with all fields in the request:

```bash
curl -X PUT http://localhost:8080/api/todos/1 \
  -H 'Content-Type: application/json' \
  -d '{"title":"Practice Spring","description":"Build a REST API","completed":true,"imageUrl":null}'
```

Delete it with `curl -i -X DELETE http://localhost:8080/api/todos/1` (returns `204 No Content`). Todo titles must not be blank and are limited to 120 characters; descriptions are limited to 1,000 characters; `imageUrl` is limited to 2,048 characters. Requests with unknown IDs return `404`.

Todos are persisted in PostgreSQL through a Spring Data JPA repository. The entity's `id` is generated as the primary key, and the nullable `image_url` column is `VARCHAR(2048)`. Hibernate updates the table schema on startup. For non-local deployments, configure `DB_URL`, `DB_USERNAME`, and `DB_PASSWORD` in the environment.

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

In this mode, the application listens on port 8080 and endpoints are available under `/api`, including `/api/todos`.

## Run with Docker

Build the WAR, then build and run the image from the project root:

```bash
mvn clean package
docker build -t aws-demo:1.0.0 .
docker run --rm -p 8080:8080 aws-demo:1.0.0
```

The Docker image uses a Java 21 runtime and runs `target/aws-demo-1.0.0.war` with its embedded server.

## Publish with GitHub Actions

The **Build and publish Docker image** workflow runs on pushes to `develop` or `main` and can also be started manually from the repository's **Actions** tab. It runs the Maven test cases, packages the application, builds the Docker image, and checks `/api/health` in a running container before publishing. To enable publishing, add the repository secrets `DOCKERHUB_USERNAME` and `DOCKERHUB_TOKEN` (a Docker Hub access token). On success, the workflow pushes `aws-demo` to Docker Hub with `latest` and the short commit SHA as tags. `latest` is updated on each push; each short-SHA tag identifies that commit's image, so you can pull a specific build with `docker pull <DOCKERHUB_USERNAME>/aws-demo:<SHORT_COMMIT_SHA>`.

## Stop the application

When running in the foreground, press `Ctrl+C` in the terminal. If it was started in the background, find its process and stop it:

```bash
ps -ef | grep '[a]ws-demo-1.0.0.war'
kill <PROCESS_ID>
```
