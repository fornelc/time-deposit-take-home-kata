package org.ikigaidigital.adapter.persistence;

import org.ikigaidigital.PostgresTestConfiguration;
import org.ikigaidigital.domain.TimeDeposit;
import org.ikigaidigital.application.TimeDepositRepository;
import org.ikigaidigital.application.TimeDepositWithWithdrawals;
import org.ikigaidigital.domain.Withdrawal;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.hibernate.SessionFactory;
import jakarta.persistence.EntityManagerFactory;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

@SpringBootTest(properties = "spring.jpa.properties.hibernate.generate_statistics=true")
@Import(PostgresTestConfiguration.class)
class TimeDepositPersistenceAdapterTest {

    @Autowired
    private TimeDepositRepository repository;

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private EntityManagerFactory entityManagerFactory;

    @BeforeEach
    void insertTwoDeposits() {
        deleteAll();
        jdbc.update("""
                INSERT INTO "timeDeposits" ("id", "planType", "openedDate", "lastInterestAppliedDate", "balance")
                VALUES (2, 'student', DATE '2024-02-01', DATE '2024-05-01', 2000.00),
                       (1, 'basic',   DATE '2024-01-01', NULL,              1000.50)""");
        jdbc.update("""
                INSERT INTO "withdrawals" ("id", "timeDepositId", "amount", "date")
                VALUES (11, 1, 25.00, DATE '2024-04-01'),
                       (10, 1, 10.50, DATE '2024-03-01')""");
    }

    @AfterEach
    void deleteAll() {
        jdbc.update("DELETE FROM \"withdrawals\"");
        jdbc.update("DELETE FROM \"timeDeposits\"");
    }

    @Test
    void findsEveryDepositInIdOrder() {
        assertThat(repository.findAllForUpdate())
                .extracting(TimeDeposit::getId, TimeDeposit::getPlanType, TimeDeposit::getBalance,
                        TimeDeposit::getOpenedDate, TimeDeposit::getLastInterestAppliedDate)
                .containsExactly(
                        tuple(1, "basic", 1000.50, LocalDate.of(2024, 1, 1), null),
                        tuple(2, "student", 2000.00, LocalDate.of(2024, 2, 1), LocalDate.of(2024, 5, 1)));
    }

    @Test
    void findsEachDepositWithItsOwnWithdrawals() {
        List<TimeDepositWithWithdrawals> found = repository.findAllWithWithdrawals();

        assertThat(found).extracting(item -> item.deposit().getId()).containsExactly(1, 2);
        assertThat(found.get(0).withdrawals()).containsExactly(
                new Withdrawal(10, new BigDecimal("10.50"), LocalDate.of(2024, 3, 1)),
                new Withdrawal(11, new BigDecimal("25.00"), LocalDate.of(2024, 4, 1)));
        assertThat(found.get(1).withdrawals()).isEmpty();
    }

    @Test
    void loadsEveryDepositAndItsWithdrawalsWithOneQuery() {
        var statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
        statistics.clear();

        repository.findAllWithWithdrawals();

        assertThat(statistics.getPrepareStatementCount()).isEqualTo(1);
    }

    @Test
    void savesTheBalanceAndTheLastInterestDate() {
        TimeDeposit deposit = repository.findAllForUpdate().get(0);
        deposit.setBalance(1001.33);
        deposit.setLastInterestAppliedDate(LocalDate.of(2024, 6, 15));

        repository.updateBalances(List.of(deposit));

        assertThat(storedColumn("balance", 1)).isEqualTo("1001.33");
        assertThat(storedColumn("lastInterestAppliedDate", 1)).isEqualTo("2024-06-15");
        assertThat(storedColumn("balance", 2)).isEqualTo("2000.00");
        // nothing but those two columns is touched
        assertThat(storedColumn("planType", 1)).isEqualTo("basic");
        assertThat(storedColumn("openedDate", 1)).isEqualTo("2024-01-01");
    }

    @Test
    void savesEveryDepositInTheList() {
        List<TimeDeposit> deposits = repository.findAllForUpdate();
        deposits.get(0).setBalance(1001.33);
        deposits.get(1).setBalance(2005.00);

        repository.updateBalances(deposits);

        assertThat(storedColumn("balance", 1)).isEqualTo("1001.33");
        assertThat(storedColumn("balance", 2)).isEqualTo("2005.00");
    }

    @ParameterizedTest(name = "{0} is stored as {1}")
    @CsvSource({
            "123.96000000000001, 123.96",
            "10.125,             10.13",
    })
    void storesTheBalanceInWholeCents(double balance, String stored) {
        TimeDeposit deposit = repository.findAllForUpdate().get(0);
        deposit.setBalance(balance);

        repository.updateBalances(List.of(deposit));

        assertThat(storedColumn("balance", 1)).isEqualTo(stored);
    }

    private String storedColumn(String column, int id) {
        return jdbc.queryForObject(
                "SELECT \"%s\"::text FROM \"timeDeposits\" WHERE \"id\" = ?".formatted(column),
                String.class, id);
    }
}
