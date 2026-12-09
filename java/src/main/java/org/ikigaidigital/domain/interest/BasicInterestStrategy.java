package org.ikigaidigital.domain.interest;

import org.ikigaidigital.domain.TimeDeposit;

/** 1% a year, once the deposit is more than 30 days old. */
public class BasicInterestStrategy implements InterestStrategy {

    private static final double ANNUAL_RATE = 0.01;
    private static final int DAYS_WITHOUT_INTEREST = 30;

    @Override
    public String planType() {
        return "basic";
    }

    @Override
    public double monthlyInterest(TimeDeposit deposit, long ageInDays) {
        if (ageInDays <= DAYS_WITHOUT_INTEREST) {
            return 0;
        }
        return deposit.getBalance() * ANNUAL_RATE / MONTHS_PER_YEAR;
    }
}
