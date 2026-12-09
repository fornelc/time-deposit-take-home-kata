package org.ikigaidigital.domain;

import org.ikigaidigital.domain.interest.InterestStrategy;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Characterization tests: they record what updateBalance does today, so that a refactoring
 * cannot change it unnoticed. Expected values are literals on purpose.
 */
class TimeDepositCalculatorTest {

    private static final LocalDate AS_OF = LocalDate.of(2024, 6, 15);

    private final TimeDepositCalculator calculator = new TimeDepositCalculator();

    @ParameterizedTest(name = "{0}, {1} days old: 1000.00 becomes {2}")
    @CsvSource({
            "basic,    30, 1000.00",
            "basic,    31, 1000.83",
            "basic,   366, 1000.83",
            "student,  30, 1000.00",
            "student,  31, 1002.50",
            "student, 365, 1002.50",
            "student, 366, 1000.00",
            "premium,  31, 1000.00",
            "premium,  45, 1000.00",
            "premium,  46, 1004.17",
            "premium, 366, 1004.17",
    })
    void appliesTheRuleOfEachPlanAtItsAgeLimits(String planType, int ageInDays, double expectedBalance) {
        TimeDeposit deposit = deposit(planType, 1000.00, ageInDays);

        calculator.updateBalance(List.of(deposit), AS_OF);

        assertThat(deposit.getBalance()).isEqualTo(expectedBalance);
    }

    @ParameterizedTest(name = "\"{0}\" earns nothing")
    @CsvSource({"gold", "Basic", "STUDENT", "''"})
    void ignoresPlanTypesItDoesNotKnow(String planType) {
        TimeDeposit deposit = deposit(planType, 1000.00, 100);

        calculator.updateBalance(List.of(deposit), AS_OF);

        assertThat(deposit.getBalance()).isEqualTo(1000.00);
        assertThat(deposit.getLastInterestAppliedDate()).isNull();
    }

    @ParameterizedTest(name = "{0} balance {1} becomes {2}")
    @CsvSource({
            // interest is exactly 0.125, rounded half-up to 0.13
            "basic,       150.00,        150.13",
            // 0.015 is held as 0.01499..., so it rounds down
            "basic,        18.00,         18.01",
            // 0.005 is held as 0.00500...01, so it rounds up
            "basic,         6.00,          6.01",
            "basic,   1234567.00,    1235595.81",
            // only the interest is rounded, never the resulting balance
            "premium,     123.45, 123.96000000000001",
    })
    void roundsTheInterestToTwoDecimals(String planType, double balance, double expectedBalance) {
        TimeDeposit deposit = deposit(planType, balance, 100);

        calculator.updateBalance(List.of(deposit), AS_OF);

        assertThat(deposit.getBalance()).isEqualTo(expectedBalance);
    }

    @Test
    void measuresAgeInCalendarDaysFromTheOpeningDate() {
        TimeDeposit deposit = new TimeDeposit(1, "basic", 1000.00, LocalDate.of(2024, 1, 1));

        calculator.updateBalance(List.of(deposit), LocalDate.of(2024, 1, 31));
        assertThat(deposit.getBalance()).isEqualTo(1000.00);

        calculator.updateBalance(List.of(deposit), LocalDate.of(2024, 2, 1));
        assertThat(deposit.getBalance()).isEqualTo(1000.83);
    }

    @Test
    void paysNothingWhenTheAsOfDateIsBeforeTheOpeningDate() {
        TimeDeposit deposit = deposit("basic", 1000.00, -100);

        calculator.updateBalance(List.of(deposit), AS_OF);

        assertThat(deposit.getBalance()).isEqualTo(1000.00);
        assertThat(deposit.getLastInterestAppliedDate()).isNull();
    }

    @Test
    void recordsTheAsOfDateWhenInterestIsPaid() {
        TimeDeposit deposit = deposit("basic", 1000.00, 100);

        calculator.updateBalance(List.of(deposit), AS_OF);

        assertThat(deposit.getLastInterestAppliedDate()).isEqualTo(AS_OF);
    }

    @Test
    void recordsTheAsOfDateEvenWhenTheInterestRoundsToZero() {
        TimeDeposit deposit = deposit("basic", 1.00, 100);

        calculator.updateBalance(List.of(deposit), AS_OF);

        assertThat(deposit.getBalance()).isEqualTo(1.00);
        assertThat(deposit.getLastInterestAppliedDate()).isEqualTo(AS_OF);
    }

    @Test
    void keepsThePreviousDateWhenNoInterestIsPaid() {
        LocalDate previous = LocalDate.of(2023, 12, 1);
        TimeDeposit deposit = new TimeDeposit(1, "student", 1000.00, AS_OF.minusDays(400), previous);

        calculator.updateBalance(List.of(deposit), AS_OF);

        assertThat(deposit.getLastInterestAppliedDate()).isEqualTo(previous);
    }

    @Test
    void paysAgainWhenRunTwiceForTheSameDate() {
        TimeDeposit deposit = deposit("student", 2000.00, 100);

        calculator.updateBalance(List.of(deposit), AS_OF);
        calculator.updateBalance(List.of(deposit), AS_OF);

        assertThat(deposit.getBalance()).isEqualTo(2010.01);
    }

    @Test
    void updatesEveryDepositInTheList() {
        TimeDeposit basic = deposit("basic", 3000.00, 100);
        TimeDeposit student = deposit("student", 2000.00, 400);
        TimeDeposit premium = deposit("premium", 1200.00, 100);

        calculator.updateBalance(List.of(basic, student, premium), AS_OF);

        assertThat(basic.getBalance()).isEqualTo(3002.50);
        assertThat(student.getBalance()).isEqualTo(2000.00);
        assertThat(premium.getBalance()).isEqualTo(1205.00);
    }

    @Test
    void appliesANewPlanWithoutChangingTheCalculationLogic() {
        InterestStrategy flatBonus = new InterestStrategy() {
            @Override
            public String planType() {
                return "gold";
            }

            @Override
            public double monthlyInterest(TimeDeposit deposit, long ageInDays) {
                return 7.50;
            }
        };
        TimeDeposit deposit = deposit("gold", 1000.00, 1);

        new TimeDepositCalculator(List.of(flatBonus)).updateBalance(List.of(deposit), AS_OF);

        assertThat(deposit.getBalance()).isEqualTo(1007.50);
    }

    private static TimeDeposit deposit(String planType, double balance, int ageInDays) {
        return new TimeDeposit(1, planType, balance, AS_OF.minusDays(ageInDays));
    }
}
