package com.finance.backend;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
class FinanceBackendApplicationTests {

    @Test
    void contextLoads() {
        // Verifies that the Spring context boots up without errors
    }
}
