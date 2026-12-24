package com.finances.account.components.services;

import com.finances.account.components.respositories.BankAccountRepository;
import com.finances.account.exceptions.BankAccountNotFoundException;
import com.finances.account.models.BankAccount;
import com.finances.account.models.dtos.BankAccountDTO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class BankAccountService {
    private final BankAccountRepository bankAccountRepository;

    public BankAccountService(BankAccountRepository bankAccountRepository) {
        this.bankAccountRepository = bankAccountRepository;
    }

    @Transactional
    public BankAccountDTO.Response createBankAccount(BankAccountDTO.Request req) {
        BankAccount entity = new BankAccount();

        entity.setName(req.name());
        entity.setTransactions(new ArrayList<>() {
        });

        BankAccount saved  = bankAccountRepository.save(entity);
        return new BankAccountDTO.Response(saved.getId(), saved.getName());
    }

    @Transactional(readOnly = true)
    public List<BankAccountDTO.Response> getBankAccounts() {
        return bankAccountRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    private BankAccountDTO.Response toResponse(BankAccount account) {
        return new BankAccountDTO.Response(
                account.getId(),
                account.getName()
        );
    }

    @Transactional(readOnly = true)
    public BankAccountDTO.Response getBankAccountById(UUID id) {
        BankAccount account = bankAccountRepository.findById(id).orElseThrow(
                () -> new BankAccountNotFoundException("No bank account with id: %s".formatted(id))
        );

        return toResponse(account);
    }
}
