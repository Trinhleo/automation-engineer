package com.example.automation;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Main entry point for the Automation Engineer application.
 *
 * <p>This class boots the Spring application. Scheduling is enabled via a
 * dedicated conditional configuration (see com.example.automation.config.SchedulingConfig)
 * so that tests and slices are not impacted by scheduling infrastructure.</p>
 */
@SpringBootApplication
public class AutomationApplication {

    /**
     * Program entry point. Delegates to Spring Boot to bootstrap the
     * application. Accepts an optional array of arguments that can be
     * consumed by Spring Boot and your application.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        SpringApplication.run(AutomationApplication.class, args);
    }
}