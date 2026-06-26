package com.apitester;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Smoke test that verifies the Spring Boot application context loads
 * successfully with all beans, security configuration, and database wiring.
 */
@SpringBootTest
@DisplayName("Application Context")
class ApiTesterApplicationTest {

    @Test
    @DisplayName("Spring context should load without errors")
    void contextLoads() {
        // If this test passes, the application context started successfully.
        // All beans are wired, security is configured, and the H2 database is reachable.
    }
}
