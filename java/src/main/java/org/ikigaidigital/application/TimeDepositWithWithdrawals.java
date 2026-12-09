package org.ikigaidigital.application;

import org.ikigaidigital.domain.Withdrawal;
import org.ikigaidigital.domain.TimeDeposit;

import java.util.List;

public record TimeDepositWithWithdrawals(TimeDeposit deposit, List<Withdrawal> withdrawals) {
}
