package com.example.automation.api;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Simple REST controller exposing a greeting endpoint. This demonstrates
 * that the project is configured for web support and can serve HTTP requests.
 */
@RestController
public class HelloController {

    /**
     * Handles GET requests to {@code /hello} and returns a greeting message.
     *
     * @return a welcome message
     */
    @GetMapping("/hello")
    public String sayHello() {
        return "Hello from the Automation Engineer Spring Boot project!";
    }
}