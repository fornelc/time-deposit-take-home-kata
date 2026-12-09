package org.ikigaidigital.domain.interest;

import org.ikigaidigital.domain.TimeDeposit;

/** 5% a year, once the deposit is more than 45 days old. */
public class PremiumInterestStrategy implements InterestStrategy {

    private static final double ANNUAL_RATE = 0.05;
    private static final int DAYS_WITHOUT_INTEREST = 45;

    @Override
    public String planType() {
        return "premium";
    }

    @Override
    public double monthlyInterest(TimeDeposit deposit, long ageInDays) {
        if (ageInDays <= DAYS_WITHOUT_INTEREST) {
            return 0;
        }
        return deposit.getBalance() * ANNUAL_RATE / MONTHS_PER_YEAR;
    }
}
