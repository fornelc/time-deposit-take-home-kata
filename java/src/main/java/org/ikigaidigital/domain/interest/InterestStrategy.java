package org.ikigaidigital.domain.interest;

import org.ikigaidigital.domain.TimeDeposit;

/** The interest rule of one plan type. */
public interface InterestStrategy {

    int MONTHS_PER_YEAR = 12;

    /** The value of {@link TimeDeposit#getPlanType()} this rule applies to. */
    String planType();

    /**
     * One month of interest, not rounded. Zero when the deposit earns nothing at this age.
     * Rounding is left to the caller, which also needs to know whether the unrounded value is positive.
     */
    double monthlyInterest(TimeDeposit deposit, long ageInDays);
}
