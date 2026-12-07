package org.ikigaidigital.interest;

import org.ikigaidigital.TimeDeposit;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class InterestStrategyTest {

    @ParameterizedTest(name = "{0} days: {1}")
    @CsvSource({"30, 0.0", "31, 1.0", "366, 1.0"})
    void basic(long ageInDays, double expected) {
        assertThat(interest(new BasicInterestStrategy(), 1200.00, ageInDays)).isEqualTo(expected);
    }

    @ParameterizedTest(name = "{0} days: {1}")
    @CsvSource({"30, 0.0", "31, 3.0", "365, 3.0", "366, 0.0"})
    void student(long ageInDays, double expected) {
        assertThat(interest(new StudentInterestStrategy(), 1200.00, ageInDays)).isEqualTo(expected);
    }

    @ParameterizedTest(name = "{0} days: {1}")
    @CsvSource({"45, 0.0", "46, 5.0", "366, 5.0"})
    void premium(long ageInDays, double expected) {
        assertThat(interest(new PremiumInterestStrategy(), 1200.00, ageInDays)).isEqualTo(expected);
    }

    @Test
    void leavesTheInterestUnrounded() {
        assertThat(interest(new BasicInterestStrategy(), 150.00, 100)).isEqualTo(0.125);
    }

    @Test
    void namesThePlanTypeEachRuleAppliesTo() {
        assertThat(new BasicInterestStrategy().planType()).isEqualTo("basic");
        assertThat(new StudentInterestStrategy().planType()).isEqualTo("student");
        assertThat(new PremiumInterestStrategy().planType()).isEqualTo("premium");
    }

    private static double interest(InterestStrategy strategy, double balance, long ageInDays) {
        TimeDeposit deposit = new TimeDeposit(1, strategy.planType(), balance, LocalDate.of(2024, 1, 1));
        return strategy.monthlyInterest(deposit, ageInDays);
    }
}
