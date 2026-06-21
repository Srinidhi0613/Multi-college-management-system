package com.collegems;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

/**
 * Smoke test to ensure the Spring application context loads successfully
 * with all beans wired (controllers, services, repositories, mappers).
 *
 * Uses an in-memory H2 database so this test does not require a running
 * PostgreSQL instance.
 */
@SpringBootTest
@ActiveProfiles("test")
@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:h2:mem:testdb;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.jpa.database-platform=org.hibernate.dialect.H2Dialect"
})
class CollegeManagementSystemApplicationTests {

    @Test
    void contextLoads() {
        // If the Spring context fails to start, this test will fail with
        // a detailed stack trace pointing to the misconfigured bean.
    }
}
