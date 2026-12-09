package org.ikigaidigital.application;

import org.ikigaidigital.domain.TimeDeposit;

import java.util.List;

/** What the application needs from storage, whatever the storage is. */
public interface TimeDepositRepository {

    /**
     * Loads every deposit and locks it until the current transaction ends, so that a second
     * update waits instead of calculating from balances that are about to change.
     */
    List<TimeDeposit> findAllForUpdate();

    List<TimeDepositWithWithdrawals> findAllWithWithdrawals();

    /** Saves the balance and the last interest date of deposits that are already stored. */
    void updateBalances(List<TimeDeposit> deposits);
}
