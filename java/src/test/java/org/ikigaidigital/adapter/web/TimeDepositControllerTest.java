package org.ikigaidigital.adapter.web;

import org.ikigaidigital.PostgresTestConfiguration;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(PostgresTestConfiguration.class)
class TimeDepositControllerTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private JdbcTemplate jdbc;

    @BeforeEach
    void emptyTheTables() {
        deleteAll();
    }

    @AfterEach
    void deleteAll() {
        jdbc.update("DELETE FROM \"withdrawals\"");
        jdbc.update("DELETE FROM \"timeDeposits\"");
    }

    @Test
    void returnsEveryDepositWithItsWithdrawals() throws Exception {
        jdbc.update("""
                INSERT INTO "timeDeposits" ("id", "planType", "openedDate", "lastInterestAppliedDate", "balance")
                VALUES (1, 'basic',   DATE '2024-01-01', NULL,              1000.50),
                       (2, 'student', DATE '2024-02-01', DATE '2024-05-01', 2000.00)""");
        jdbc.update("""
                INSERT INTO "withdrawals" ("id", "timeDepositId", "amount", "date")
                VALUES (10, 1, 10.50, DATE '2024-03-01')""");

        mvc.perform(get("/time-deposits"))
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        [
                          {"id": 1, "planType": "basic", "balance": 1000.50, "openedDate": "2024-01-01",
                           "lastInterestAppliedDate": null,
                           "withdrawals": [{"id": 10, "amount": 10.50, "date": "2024-03-01"}]},
                          {"id": 2, "planType": "student", "balance": 2000.00, "openedDate": "2024-02-01",
                           "lastInterestAppliedDate": "2024-05-01",
                           "withdrawals": []}
                        ]""", JsonCompareMode.STRICT));
    }

    @Test
    void returnsAnEmptyListWhenThereAreNoDeposits() throws Exception {
        mvc.perform(get("/time-deposits"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]", JsonCompareMode.STRICT));
    }
}
