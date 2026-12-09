package org.ikigaidigital.application;

import org.ikigaidigital.domain.TimeDeposit;
import org.ikigaidigital.domain.TimeDepositCalculator;
import org.jspecify.annotations.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

@Service
public class UpdateBalances {

    private final TimeDepositRepository repository;
    private final TimeDepositCalculator calculator;
    private final Clock clock;

    public UpdateBalances(TimeDepositRepository repository, TimeDepositCalculator calculator, Clock clock) {
        this.repository = repository;
        this.calculator = calculator;
        this.clock = clock;
    }

    /** Pays one month of interest to every deposit, as of the given date or else today. */
    @Transactional
    public void update(@Nullable LocalDate date) {
        LocalDate asOfDate = date != null ? date : LocalDate.now(clock);

        List<TimeDeposit> deposits = repository.findAllForUpdate();
        calculator.updateBalance(deposits, asOfDate);
        repository.updateBalances(deposits);
    }
}
