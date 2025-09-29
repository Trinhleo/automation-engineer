Project: Automation Engineer Spring Boot Project (Java 17, Spring Boot 3.1.x)

This document captures project-specific knowledge to accelerate development, testing, and debugging. It assumes familiarity with Java, Maven, and Spring Boot.

1) Build and configuration
- Requirements
  - JDK: 17+
  - Maven: 3.8+ (tested with 3.9.x)
  - Spring Boot: 3.1.2 (managed by spring-boot-starter-parent)

- Build, run, package
  - Build: mvn -q -DskipTests package
  - Run (dev): mvn spring-boot:run
  - Run (jar): mvn -q -DskipTests package && java -jar target/automation-engineer-0.0.1-SNAPSHOT.jar

- Application entrypoint and scheduling
  - com.example.automation.AutomationApplication is annotated with @SpringBootApplication and @EnableScheduling, which activates any @Scheduled tasks.
  - The worker com.example.automation.worker.ScheduledWorker runs every 60,000 ms (fixedRate = 60000) and logs an INFO line each run. To change schedule, adjust @Scheduled or drive via properties using cron expressions if refactored accordingly.

- Configuration surface (src/main/resources/application.properties)
  - Typical overrides:
    - server.port=8080 (change to move off a busy port)
    - logging.level.com.example=DEBUG (enable verbose logs for this codebase)
    - spring.task.scheduling.enabled=true|false (you can add this to disable scheduled workers for specific profiles or tests)
  - Profiles: Use -Dspring.profiles.active=dev|test|prod to switch behavior. For tests you can add @ActiveProfiles("test").

- Notable runtime behavior
  - Web layer: Enabled by spring-boot-starter-web; HelloController exposes GET /hello returning a static message.
  - Logs: Default Logback config via Spring Boot; the worker logs on every tick.

2) Testing
- Stack
  - JUnit Jupiter (JUnit 5) via spring-boot-starter-test
  - Spring Test (MockMvc, @WebMvcTest, @SpringBootTest)
  - Maven Surefire plugin is managed by Spring Boot parent and already JUnit 5–ready. No additional surefire config required for typical usage.

- Running tests
  - All tests: mvn -q test
  - Specific test class: mvn -q -Dtest=FullyQualifiedClassName test
    - Example: mvn -q -Dtest=com.example.automation.api.HelloControllerTest test
  - Specific method: mvn -q -Dtest=HelloControllerTest#helloEndpointReturnsExpectedMessage test

- Avoiding scheduled tasks during tests
  - Preferred: keep slice tests like @WebMvcTest which don’t start scheduling.
  - For @SpringBootTest, disable schedulers with any of:
    - @TestPropertySource(properties = "spring.task.scheduling.enabled=false")
    - @ActiveProfiles("test") and set spring.task.scheduling.enabled=false in src/test/resources/application-test.properties

- Creating a new test (example verified locally)
  - The following JUnit 5 + MockMvc example was created and executed successfully against this project:

    package com.example.automation.api;

    import org.junit.jupiter.api.Test;
    import org.springframework.beans.factory.annotation.Autowired;
    import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
    import org.springframework.test.web.servlet.MockMvc;

    import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
    import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
    import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

    @WebMvcTest(HelloController.class)
    class HelloControllerTest {
        @Autowired
        private MockMvc mockMvc;

        @Test
        void helloEndpointReturnsExpectedMessage() throws Exception {
            mockMvc.perform(get("/hello"))
                  .andExpect(status().isOk())
                  .andExpect(content().string("Hello from the Automation Engineer Spring Boot project!"));
        }
    }

  - Notes:
    - Use @WebMvcTest for controller-only tests; it spins up minimal context and is fast.
    - Use @SpringBootTest when you need full context, but consider disabling scheduling for determinism.

- Adding more tests
  - Package structure under src/test/java should mirror src/main/java for clarity.
  - For scheduled work:
    - Extract logic into a service and test it directly as a unit test.
    - Use a fake Clock/TimeSource or inject a scheduler interface to avoid waiting.
  - For REST, prefer MockMvc/WebTestClient slice tests over full-context unless necessary.

3) Additional development guidelines
- Code style
  - Java 17 language features acceptable (records, sealed types if needed, text blocks).
  - Keep public API messages and paths stable; /hello is used by tests/docs.
  - Prefer constructor injection for components and services.

- Observability
  - Log with SLF4J; keep worker logs concise. Use structured markers if adding high-frequency logging.

- Scheduling best practices
  - For fixedRate tasks, ensure idempotency; overlapping executions can occur if work time exceeds the period.
  - Consider fixedDelay if you need back-to-back execution with no overlap.
  - Externalize schedules via properties for environment-specific tuning.

- Configuration hygiene
  - Keep application.properties minimal; prefer profile-specific files or environment variables for secrets and env-specific values.

- Local manual checks
  - Start app: mvn spring-boot:run
  - Verify endpoint: curl http://localhost:8080/hello
  - Observe worker logs: look for "Scheduled worker executed" INFO lines each minute.

Validation status for this document
- The sample MockMvc test above was executed successfully in this repository before documenting it here.
- Build and run commands have been validated against the current pom.xml (Spring Boot 3.1.2, Java 17).
