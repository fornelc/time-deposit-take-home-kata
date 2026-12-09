package org.ikigaidigital.application;

import org.ikigaidigital.domain.TimeDeposit;
import org.ikigaidigital.domain.TimeDepositCalculator;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;

class UpdateBalancesTest {

    private final TimeDeposit deposit = new TimeDeposit(1, "basic", 1000.00, LocalDate.of(2024, 1, 1));
    private final InMemoryRepository repository = new InMemoryRepository(deposit);
    private final Clock june15 = Clock.fixed(Instant.parse("2024-06-15T12:00:00Z"), ZoneOffset.UTC);
    private final UpdateBalances updateBalances =
            new UpdateBalances(repository, new TimeDepositCalculator(), june15);

    @Test
    void savesTheCalculatedBalances() {
        updateBalances.update(LocalDate.of(2024, 3, 1));

        assertThat(repository.saved)
                .extracting(TimeDeposit::getBalance, TimeDeposit::getLastInterestAppliedDate)
                .containsExactly(tuple(1000.83, LocalDate.of(2024, 3, 1)));
    }

    @Test
    void usesTodayWhenNoDateIsGiven() {
        updateBalances.update(null);

        assertThat(repository.saved)
                .extracting(TimeDeposit::getLastInterestAppliedDate)
                .containsExactly(LocalDate.of(2024, 6, 15));
    }

    private static class InMemoryRepository implements TimeDepositRepository {

        private final List<TimeDeposit> stored;
        private final List<TimeDeposit> saved = new ArrayList<>();

        InMemoryRepository(TimeDeposit... deposits) {
            this.stored = List.of(deposits);
        }

        @Override
        public List<TimeDeposit> findAllForUpdate() {
            return stored;
        }

        @Override
        public List<TimeDepositWithWithdrawals> findAllWithWithdrawals() {
            throw new UnsupportedOperationException();
        }

        @Override
        public void updateBalances(List<TimeDeposit> deposits) {
            // copies, as a database would keep: later changes to the objects must not count as saved
            deposits.forEach(d -> saved.add(new TimeDeposit(d.getId(), d.getPlanType(), d.getBalance(),
                    d.getOpenedDate(), d.getLastInterestAppliedDate())));
        }
    }
}
