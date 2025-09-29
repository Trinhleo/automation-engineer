package com.example.automation.test;

import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

/**
 * Ensures Byte Buddy experimental support is enabled for the entire test run.
 *
 * This is required when running tests on Java 25 with Mockito/Byte Buddy versions
 * pulled in transitively by Spring Boot 3.1.x, as Byte Buddy needs the system
 * property {@code net.bytebuddy.experimental=true} to operate.
 */
public class ByteBuddyExperimentalExtension implements BeforeAllCallback {
    @Override
    public void beforeAll(ExtensionContext context) {
        // Idempotent: safe to call multiple times during a full test run
        System.setProperty("net.bytebuddy.experimental", "true");
    }
}
