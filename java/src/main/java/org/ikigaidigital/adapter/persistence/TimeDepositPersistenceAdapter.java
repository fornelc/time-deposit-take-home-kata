package org.ikigaidigital.adapter.persistence;

import org.ikigaidigital.domain.TimeDeposit;
import org.ikigaidigital.application.TimeDepositRepository;
import org.ikigaidigital.application.TimeDepositWithWithdrawals;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Repository
class TimeDepositPersistenceAdapter implements TimeDepositRepository {

    private final TimeDepositJpaRepository jpaRepository;

    TimeDepositPersistenceAdapter(TimeDepositJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    @Transactional
    public List<TimeDeposit> findAllForUpdate() {
        return jpaRepository.findAllLockingRows().stream()
                .map(TimeDepositEntity::toDomain)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<TimeDepositWithWithdrawals> findAllWithWithdrawals() {
        return jpaRepository.findAllFetchingWithdrawals().stream()
                .map(TimeDepositEntity::toDomainWithWithdrawals)
                .toList();
    }

    @Override
    @Transactional
    public void updateBalances(List<TimeDeposit> deposits) {
        Map<Integer, TimeDeposit> depositsById = deposits.stream()
                .collect(Collectors.toMap(TimeDeposit::getId, Function.identity()));

        // one query for all of them; JPA writes the changes when the transaction commits
        for (TimeDepositEntity entity : jpaRepository.findAllById(depositsById.keySet())) {
            entity.updateBalanceFrom(depositsById.get(entity.getId()));
        }
    }
}
