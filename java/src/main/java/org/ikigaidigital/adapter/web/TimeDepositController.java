package org.ikigaidigital.adapter.web;

import org.ikigaidigital.domain.TimeDeposit;
import org.ikigaidigital.adapter.web.api.TimeDepositsApi;
import org.ikigaidigital.adapter.web.model.Withdrawal;
import org.ikigaidigital.application.ListTimeDeposits;
import org.ikigaidigital.application.TimeDepositWithWithdrawals;
import org.ikigaidigital.application.UpdateBalances;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@RestController
class TimeDepositController implements TimeDepositsApi {

    private final ListTimeDeposits listTimeDeposits;

    private final UpdateBalances updateBalances;

    TimeDepositController(ListTimeDeposits listTimeDeposits, UpdateBalances updateBalances) {
        this.listTimeDeposits = listTimeDeposits;
        this.updateBalances = updateBalances;
    }

    @Override
    public ResponseEntity<List<org.ikigaidigital.adapter.web.model.TimeDeposit>> getTimeDeposits() {
        return ResponseEntity.ok(listTimeDeposits.list().stream()
                .map(TimeDepositController::toResponse)
                .toList());
    }

    @Override
    public ResponseEntity<Void> updateBalances(LocalDate date) {
        updateBalances.update(date);
        return ResponseEntity.noContent().build();
    }

    /** From the domain objects to the shape the API contract promises. */
    private static org.ikigaidigital.adapter.web.model.TimeDeposit toResponse(TimeDepositWithWithdrawals item) {
        TimeDeposit deposit = item.deposit();
        List<Withdrawal> withdrawals = item.withdrawals().stream()
                .map(w -> new Withdrawal(w.id(), w.amount(), w.date()))
                .toList();

        return new org.ikigaidigital.adapter.web.model.TimeDeposit(
                deposit.getId(),
                deposit.getPlanType(),
                BigDecimal.valueOf(deposit.getBalance()).setScale(2, RoundingMode.HALF_UP),
                deposit.getOpenedDate(),
                deposit.getLastInterestAppliedDate(),
                withdrawals);
    }
}
