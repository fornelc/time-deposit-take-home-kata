package org.ikigaidigital.application;

import org.ikigaidigital.PostgresTestConfiguration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDate;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Import(PostgresTestConfiguration.class)
class ConcurrentUpdateBalancesTest {

    private static final LocalDate AS_OF = LocalDate.of(2024, 6, 15);

    @Autowired
    private UpdateBalances updateBalances;

    @Autowired
    private TransactionTemplate transaction;

    @Autowired
    private JdbcTemplate jdbc;

    @AfterEach
    void deleteDeposits() {
        jdbc.update("DELETE FROM \"timeDeposits\"");
    }

    @Test
    void aSecondUpdateWaitsForTheFirstAndPaysOnItsResult() throws Exception {
        jdbc.update("""
                INSERT INTO "timeDeposits" ("id", "planType", "openedDate", "balance")
                VALUES (1, 'basic', DATE '2024-01-01', 1000.00)""");

        CompletableFuture<Void> second = transaction.execute(status -> {
            updateBalances.update(AS_OF);   // the first update, not committed yet

            CompletableFuture<Void> other = CompletableFuture.runAsync(() -> updateBalances.update(AS_OF));
            assertThatThrownBy(() -> other.get(1, TimeUnit.SECONDS)).isInstanceOf(TimeoutException.class);
            return other;
        });
        second.get(10, TimeUnit.SECONDS);

        // 1000.00 + 0.83, then 1000.83 + 0.83
        assertThat(jdbc.queryForObject("SELECT \"balance\"::text FROM \"timeDeposits\"", String.class))
                .isEqualTo("1001.66");
    }
}
