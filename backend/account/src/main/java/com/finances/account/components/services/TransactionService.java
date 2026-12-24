package com.finances.account.components.services;

import com.finances.account.components.respositories.BankAccountRepository;
import com.finances.account.components.respositories.TransactionRepository;
import com.finances.account.exceptions.BankAccountNotFoundException;
import com.finances.account.exceptions.TransactionNotFoundException;
import com.finances.account.models.BankAccount;
import com.finances.account.models.Transaction;
import com.finances.account.models.dtos.TransactionDTO;
import com.finances.account.utils.TransactionType;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.YearMonth;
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

    @Transactional(readOnly = true)
    public List<TransactionDTO.Response> findFilteredTransactions(YearMonth month,
                                                                  TransactionType type) {
        return transactionRepository.findAll().stream()
                .filter(transaction -> month == null || month.equals(YearMonth.from(transaction.getTransactionDate())))
                .filter(transaction -> type == null || transaction.getType() == type)
                .map(this::toResponse)
                .toList();
    }

    private TransactionDTO.Response toResponse(Transaction t) {
        return new TransactionDTO.Response(
                t.getId(),
                t.getAmount(),
                t.getTransactionDate(),
                t.getType(),
                t.getCategory(),
                t.getCurrency(),
                t.getBankAccount().getId()
        );
    }

    @Transactional(readOnly = true)
    public TransactionDTO.Response findTransactionById(UUID id) {
        Transaction transaction = transactionRepository.findById(id).orElseThrow(
                () -> new TransactionNotFoundException("No transaction with id: %s".formatted(id))
        );

        return toResponse(transaction);
    }

    @Transactional
    public void addDepositTransaction(TransactionDTO.Request req) {
        Transaction entity = addTransaction(req);

        entity.setType(TransactionType.DEPOSIT);

        transactionRepository.save(entity);
    }

    @Transactional
    public void addWithdrawTransaction(TransactionDTO.Request req) {
        Transaction entity = addTransaction(req);

        entity.setType(TransactionType.WITHDRAW);

        transactionRepository.save(entity);
    }

    public Transaction addTransaction(TransactionDTO.Request req) {
        Transaction entity = new Transaction();
        BankAccount bankAccount = bankAccountRepository.findById(req.accountID()).orElseThrow(
                () -> new BankAccountNotFoundException("No bank account with id: %s".formatted(req.accountID()))
        );

        entity.setAmount(req.amount());
        entity.setCurrency(req.currency());
        entity.setTransactionDate(req.transactionDate());
        entity.setCategory(req.category());
        entity.setBankAccount(bankAccount);

        bankAccount.addTransaction(entity);

        return entity;
    }
}