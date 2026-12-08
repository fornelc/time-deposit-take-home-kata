package org.ikigaidigital;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Import(PostgresTestConfiguration.class)
class DatabaseSchemaTest {

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void createsTheTimeDepositsTable() {
        assertThat(columnsOf("timeDeposits")).containsExactly(
                "id integer NO",
                "planType character varying NO",
                "openedDate date NO",
                "lastInterestAppliedDate date YES",
                "balance numeric NO");
    }

    @Test
    void createsTheWithdrawalsTable() {
        assertThat(columnsOf("withdrawals")).containsExactly(
                "id integer NO",
                "timeDepositId integer NO",
                "amount numeric NO",
                "date date NO");
    }

    @Test
    void rejectsAWithdrawalForADepositThatDoesNotExist() {
        assertThatThrownBy(() -> jdbc.update("""
                INSERT INTO "withdrawals" ("id", "timeDepositId", "amount", "date")
                VALUES (1, 999, 10.00, DATE '2024-01-01')"""))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    /** Each column as "name type nullable", in table order. */
    private List<String> columnsOf(String table) {
        return jdbc.queryForList("""
                SELECT column_name || ' ' || data_type || ' ' || is_nullable
                FROM information_schema.columns
                WHERE table_name = ?
                ORDER BY ordinal_position""", String.class, table);
    }
}
