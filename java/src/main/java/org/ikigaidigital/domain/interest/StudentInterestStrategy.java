package org.ikigaidigital.domain.interest;

import org.ikigaidigital.domain.TimeDeposit;

/** 3% a year, from day 31 to day 365. */
public class StudentInterestStrategy implements InterestStrategy {

    private static final double ANNUAL_RATE = 0.03;
    private static final int DAYS_WITHOUT_INTEREST = 30;
    private static final int LAST_DAY_WITH_INTEREST = 365;

    @Override
    public String planType() {
        return "student";
    }

    @Override
    public double monthlyInterest(TimeDeposit deposit, long ageInDays) {
        if (ageInDays <= DAYS_WITHOUT_INTEREST || ageInDays > LAST_DAY_WITH_INTEREST) {
            return 0;
        }
        return deposit.getBalance() * ANNUAL_RATE / MONTHS_PER_YEAR;
    }
}
