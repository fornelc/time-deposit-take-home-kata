package org.ikigaidigital.application;

import org.ikigaidigital.TimeDeposit;

import java.util.List;

/** What the application needs from storage, whatever the storage is. */
public interface TimeDepositRepository {

    List<TimeDeposit> findAll();

    List<TimeDepositWithWithdrawals> findAllWithWithdrawals();

    /** Saves the balance and the last interest date of deposits that are already stored. */
    void updateBalances(List<TimeDeposit> deposits);
}
