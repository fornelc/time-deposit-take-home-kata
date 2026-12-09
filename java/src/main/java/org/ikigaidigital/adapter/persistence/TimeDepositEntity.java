package org.ikigaidigital.adapter.persistence;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import org.ikigaidigital.domain.TimeDeposit;
import org.ikigaidigital.application.TimeDepositWithWithdrawals;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "timeDeposits")
class TimeDepositEntity {

    @Id
    private Integer id;
    private String planType;
    private LocalDate openedDate;
    private LocalDate lastInterestAppliedDate;
    private BigDecimal balance;

    @OneToMany
    @JoinColumn(name = "timeDepositId")
    @OrderBy("id")
    private List<WithdrawalEntity> withdrawals;

    protected TimeDepositEntity() {
        // required by JPA
    }

    Integer getId() {
        return id;
    }

    TimeDeposit toDomain() {
        return new TimeDeposit(id, planType, balance.doubleValue(), openedDate, lastInterestAppliedDate);
    }

    TimeDepositWithWithdrawals toDomainWithWithdrawals() {
        return new TimeDepositWithWithdrawals(
                toDomain(),
                withdrawals.stream().map(WithdrawalEntity::toDomain).toList());
    }

    void updateBalanceFrom(TimeDeposit deposit) {
        // the domain works with Double; the column holds whole cents
        balance = BigDecimal.valueOf(deposit.getBalance()).setScale(2, RoundingMode.HALF_UP);
        lastInterestAppliedDate = deposit.getLastInterestAppliedDate();
    }
}
