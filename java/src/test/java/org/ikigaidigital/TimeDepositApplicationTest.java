package org.ikigaidigital;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest
@Import(PostgresTestConfiguration.class)
class TimeDepositApplicationTest {

    @Test
    void startsTheApplication() {
        // fails if the Spring context cannot be created
    }
}
