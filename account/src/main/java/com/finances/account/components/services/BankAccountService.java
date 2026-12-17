package com.finances.account.components.services;

import com.finances.account.components.respositories.BankAccountRepository;
import com.finances.account.models.BankAccount;
import com.finances.account.models.Transaction;
import com.finances.account.models.dtos.CreateBankAccountRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
public class BankAccountService {
    private final BankAccountRepository bankAccountRepository;

    public BankAccountService(BankAccountRepository bankAccountRepository) {
        this.bankAccountRepository = bankAccountRepository;
    }

    @Transactional
    public void createBankAccount(CreateBankAccountRequest req) {
        BankAccount entity = new BankAccount();

        entity.setName(req.name());
        entity.setTransactions(new ArrayList<>() {
        });

        bankAccountRepository.save(entity);
    }
}
