package org.ikigaidigital.application;

import org.ikigaidigital.TimeDeposit;

import java.util.List;

public record TimeDepositWithWithdrawals(TimeDeposit deposit, List<Withdrawal> withdrawals) {
}
