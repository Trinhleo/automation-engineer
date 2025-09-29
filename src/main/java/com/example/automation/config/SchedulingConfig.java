package com.example.automation.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Enables scheduling conditionally based on the property
 * spring.task.scheduling.enabled=true (default true).
 * This avoids bringing scheduling infrastructure into slice tests like @WebMvcTest.
 */
@Configuration
@EnableScheduling
@ConditionalOnProperty(name = "spring.task.scheduling.enabled", havingValue = "true", matchIfMissing = true)
public class SchedulingConfig {
}
