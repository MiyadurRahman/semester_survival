package com.semestersurvival;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Checks that the whole Spring application starts.
 * Uses an in-memory H2 database so tests never touch your saved data.
 */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:testdb")
class BackendApplicationTests {

    @Test
    void contextLoads() {
    }
}
