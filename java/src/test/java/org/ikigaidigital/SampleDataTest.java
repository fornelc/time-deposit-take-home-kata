package org.ikigaidigital;

import org.ikigaidigital.application.ListTimeDeposits;
import org.ikigaidigital.application.UpdateBalances;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = "spring.flyway.locations=classpath:db/migration,classpath:db/sample")
@Import(PostgresTestConfiguration.class)
class SampleDataTest {

    @Autowired
    private ListTimeDeposits listTimeDeposits;

    @Autowired
    private UpdateBalances updateBalances;

    @Test
    void showsDepositsThatDoAndDoNotEarnInterestToday() {
        updateBalances.update(null);

        assertThat(listTimeDeposits.list())
                .extracting(item -> item.deposit().getBalance())
                .containsExactly(1000.83, 5000.00, 2005.00, 3000.00, 10041.67, 8000.00);
        assertThat(listTimeDeposits.list())
                .extracting(item -> item.withdrawals().size())
                .containsExactly(2, 0, 0, 0, 1, 0);
    }
}
