package com.finances.account.components.services;

import com.finances.account.components.respositories.TransactionRepository;
import com.finances.account.models.Transaction;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public class TransactionService {

    private final TransactionRepository repo;

    public TransactionService(TransactionRepository repo) {
        this.repo = repo;
    }

    public void desposit() {
        return;
    }

    public void withdraw() {
        return;
    }

    @Transactional(readOnly = true)
    public List<Transaction> getAllTransactions() {
        return repo.findAll();
    }
}