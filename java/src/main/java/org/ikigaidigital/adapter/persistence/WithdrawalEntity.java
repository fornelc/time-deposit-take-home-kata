package org.ikigaidigital.adapter.persistence;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import org.ikigaidigital.application.Withdrawal;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "withdrawals")
class WithdrawalEntity {

    @Id
    private Integer id;
    private BigDecimal amount;
    private LocalDate date;

    protected WithdrawalEntity() {
        // required by JPA
    }

    Withdrawal toDomain() {
        return new Withdrawal(id, amount, date);
    }
}
