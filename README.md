# Automation Engineer Spring Boot Project

A production-ready Spring Boot 3.1.x starter for backend automation workflows. The project demonstrates clean layering (DDD-lite), scheduled workers, REST APIs, OpenAPI/Swagger documentation, and an in-memory H2 database for local development.


## Table of Contents
- Overview
- Features
- Tech Stack
- Requirements
- Getting Started
- Configuration
- API and Documentation
- Scheduling
- Project Structure
- Testing
- Troubleshooting
- Contributing


## Overview
This template targets Automation Engineers who need a small yet realistic Spring Boot backend. It includes a Task domain to illustrate DDD-style separation (domain, repository, service, API) and a scheduled worker that interacts with the domain on a fixed cadence.


## Features
- Spring Boot application entrypoint with scheduling enabled (AutomationApplication)
- Scheduled worker (ScheduledWorker) running on a fixed interval and interacting with the Task domain
- REST endpoints
  - HelloController: GET /hello
  - TaskController: CRUD for tasks under /api/tasks
- DDD-style layering
  - Domain: Task, TaskStatus
  - Repository: TaskRepository (Spring Data JPA)
  - Application service: TaskService
- Persistence: In-memory H2 database for local/dev usage
- API documentation: OpenAPI/Swagger UI at /swagger-ui.html


## Tech Stack
- Java 17
- Spring Boot 3.1.2 (web, data-jpa, scheduling)
- H2 (runtime)
- springdoc-openapi (Swagger UI)
- JUnit 5 (spring-boot-starter-test)


## Requirements
- JDK 17+
- Maven 3.8+


## Getting Started
1) Build and run (dev):
```
mvn spring-boot:run
```
2) Explore the app:
- Greeting: http://localhost:8080/hello
- Task API: http://localhost:8080/api/tasks
- Swagger UI: http://localhost:8080/swagger-ui.html
- H2 Console: http://localhost:8080/h2-console (JDBC URL: jdbc:h2:mem:automationdb)

3) Packaging and running the jar:
```
mvn -q -DskipTests package && java -jar target/automation-engineer-0.0.1-SNAPSHOT.jar
```


## Configuration
Key properties (src/main/resources/application.properties):
- spring.datasource.url=jdbc:h2:mem:automationdb;DB_CLOSE_DELAY=-1;DB_CLOSE_ON_EXIT=FALSE
- spring.jpa.hibernate.ddl-auto=update
- spring.h2.console.enabled=true (path=/h2-console)
- springdoc.swagger-ui.path=/swagger-ui.html
- logging.level.com.example=INFO

Common overrides:
- server.port=8080
- logging.level.com.example=DEBUG
- spring.task.scheduling.enabled=true|false

Profiles:
- Use -Dspring.profiles.active=dev|test|prod when needed


## API and Documentation
- Hello endpoint: GET /hello -> simple health/greeting
- Task API base path: /api/tasks
  - POST /api/tasks {"title":"..."}
  - GET /api/tasks
  - GET /api/tasks/{id}
  - PATCH /api/tasks/{id}/title {"title":"..."}
  - PATCH /api/tasks/{id}/status {"status":"PENDING|IN_PROGRESS|DONE"}
  - DELETE /api/tasks/{id}
- OpenAPI/Swagger UI: http://localhost:8080/swagger-ui.html

Quick cURL examples:
- Create a task:
```
curl -X POST http://localhost:8080/api/tasks -H "Content-Type: application/json" -d '{"title":"My first task"}'
```
- List tasks:
```
curl http://localhost:8080/api/tasks
```
- Update status:
```
curl -X PATCH http://localhost:8080/api/tasks/1/status -H "Content-Type: application/json" -d '{"status":"IN_PROGRESS"}'
```


## Scheduling
The ScheduledWorker runs on a fixed rate and interacts with the Task domain:
- If there are no tasks, it creates an auto-generated task
- Otherwise, it promotes the first PENDING task to IN_PROGRESS

Current interval: configurable via property worker.fixed-rate (default 30000 ms). See src/main/resources/application.properties and src/main/java/com/example/automation/worker/ScheduledWorker.java.

To disable scheduling (useful for tests):
- Add @TestPropertySource(properties = "spring.task.scheduling.enabled=false"), or
- Use @ActiveProfiles("test") with spring.task.scheduling.enabled=false in src/test/resources/application-test.properties


## Project Structure
- com.example.automation.AutomationApplication — bootstraps the app, enables scheduling
- api
  - HelloController — GET /hello
  - TaskController — CRUD for tasks
- application
  - TaskService — business/application logic for tasks
- domain
  - Task, TaskStatus — aggregate root and enum
  - TaskRepository — Spring Data JPA repository
- worker
  - ScheduledWorker — periodic domain interaction
- config
  - OpenApiConfig — OpenAPI metadata


## Testing
Run all tests:
```
mvn -q test
```
Run a specific test class:
```
mvn -q -Dtest=com.example.automation.api.HelloControllerTest test
```
Run a specific method:
```
mvn -q -Dtest=TaskControllerTest#createTask test
```
Notes:
- @WebMvcTest slice tests do not start scheduling
- For @SpringBootTest, disable scheduling as shown in the Scheduling section

Smoke tests (Postman/Newman):
- Start the app in another terminal:
```
mvn spring-boot:run
```
- Ensure you have Node.js and newman installed:
```
npm i -g newman
```
- Run the smoke script (defaults to http://localhost:8080):
```
./smoke.ps1
```
- Or specify a different base URL:
```
./smoke.ps1 -BaseUrl "http://localhost:8081"
```
Files:
- postman/AutomationEngineer.postman_collection.json
- postman/automation-engineer.postman_environment.json
- smoke.ps1


## Troubleshooting
- Swagger UI not found? Verify springdoc is on the classpath and visit /swagger-ui.html
- H2 console blocked? Ensure spring.h2.console.enabled=true and use the exact JDBC URL jdbc:h2:mem:automationdb
- Port already in use? Override with -Dserver.port=0 (random) or set server.port in application.properties


## Contributing
Issues and pull requests are welcome. Please include clear reproduction steps and proposed changes. 


### One-command smoke run (automated)
If you prefer an automated flow that builds the app, starts it, waits for readiness, runs the Postman collection with Newman, and tears everything down, use the helper script:

```
./run-smoke.ps1
```

- Requirements: Java, Maven, Node.js and newman (npm i -g newman)
- You can override the base URL/port (the script will use it and set server.port accordingly):
```
./run-smoke.ps1 -BaseUrl "http://localhost:8081"
```
