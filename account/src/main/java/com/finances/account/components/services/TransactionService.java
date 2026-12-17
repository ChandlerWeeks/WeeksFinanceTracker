package com.finances.account.components.services;

import com.finances.account.components.respositories.BankAccountRepository;
import com.finances.account.components.respositories.TransactionRepository;
import com.finances.account.models.BankAccount;
import com.finances.account.models.Transaction;
import com.finances.account.models.dtos.CreateTransactionRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final BankAccountRepository bankAccountRepository;

    public TransactionService(TransactionRepository transactionRepository, BankAccountRepository bankAccountRepository) {
        this.transactionRepository = transactionRepository;
        this.bankAccountRepository = bankAccountRepository;
    }

    public void desposit() {
        return;
    }

    public void withdraw() {
        return;
    }

    @Transactional(readOnly = true)
    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll();
    }

    @Transactional
    public void addTransaction(CreateTransactionRequest req) {
        Transaction entity = new Transaction();
        BankAccount bankAccount = bankAccountRepository.findById(req.bankAccountId()).get();
        entity.setBankAccount(bankAccount);
        entity.setAmount(req.amount());
        entity.setCurrency(req.currency());
        entity.setTransactionDate(req.transactionDate());
        entity.setCategory(req.category());
        entity.setType(req.type());
    }
}