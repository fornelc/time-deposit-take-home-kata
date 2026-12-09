package org.ikigaidigital.domain;

import org.ikigaidigital.domain.interest.BasicInterestStrategy;
import org.ikigaidigital.domain.interest.InterestStrategy;
import org.ikigaidigital.domain.interest.PremiumInterestStrategy;
import org.ikigaidigital.domain.interest.StudentInterestStrategy;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

public class TimeDepositCalculator {

    private final Map<String, InterestStrategy> strategiesByPlanType;

    public TimeDepositCalculator() {
        this(List.of(
                new BasicInterestStrategy(),
                new StudentInterestStrategy(),
                new PremiumInterestStrategy()));
    }

    public TimeDepositCalculator(List<InterestStrategy> strategies) {
        this.strategiesByPlanType = strategies.stream()
                .collect(Collectors.toMap(InterestStrategy::planType, Function.identity()));
    }

    public void updateBalance(List<TimeDeposit> xs, LocalDate asOfDate) {
        for (TimeDeposit deposit : xs) {
            double interest = monthlyInterest(deposit, asOfDate);

            deposit.setBalance(deposit.getBalance() + roundToCents(interest));
            if (interest > 0) {
                deposit.setLastInterestAppliedDate(asOfDate);
            }
        }
    }

    /** Plan types without a strategy earn nothing. */
    private double monthlyInterest(TimeDeposit deposit, LocalDate asOfDate) {
        InterestStrategy strategy = strategiesByPlanType.get(deposit.getPlanType());
        if (strategy == null) {
            return 0;
        }
        long ageInDays = ChronoUnit.DAYS.between(deposit.getOpenedDate(), asOfDate);
        return strategy.monthlyInterest(deposit, ageInDays);
    }

    private static double roundToCents(double amount) {
        // new BigDecimal(double), not BigDecimal.valueOf: they round some half cents differently
        return new BigDecimal(amount).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }
}
