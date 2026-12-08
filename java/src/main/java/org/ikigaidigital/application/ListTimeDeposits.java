package org.ikigaidigital.application;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ListTimeDeposits {

    private final TimeDepositRepository repository;

    public ListTimeDeposits(TimeDepositRepository repository) {
        this.repository = repository;
    }

    public List<TimeDepositWithWithdrawals> list() {
        return repository.findAllWithWithdrawals();
    }
}
