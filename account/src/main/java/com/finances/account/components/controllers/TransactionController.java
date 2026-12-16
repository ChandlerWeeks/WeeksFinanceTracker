package com.finances.account.components.controllers;

import com.finances.account.components.services.TransactionService;
import com.finances.account.models.Transaction;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@RequestMapping ("/transactions")
@RestController
public class TransactionController {
    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @GetMapping
    List<Transaction> getTransactionList() {
        return transactionService.getAllTransactions();
    }

    @GetMapping("/{id}")
    Transaction getTransaction(@PathVariable UUID id) {
        return null;
    }

    /*
    @PostMapping("/deposits")
    void createExpense() {
        UUID newId = UUID.randomUUID();
        LocalDateTime transactionOccurrence = LocalDateTime.now();
        int amount = 32145;
        // TODO: Complete the transaction categories and fill this.
        Transaction newTransaction = new Transaction()
    }
    */
}
