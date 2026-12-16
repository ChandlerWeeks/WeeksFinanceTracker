package com.finances.transaction.components;

import com.finances.transaction.models.Transaction;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

@RequestMapping ("/transactions")
@RestController
public class TransactionController {
    UUID userId = UUID.randomUUID();

    // amount is in cents
    List<Transaction> transactionList = Arrays.asList(
            new Transaction(UUID.randomUUID(), userId, LocalDateTime.of(2026, 12, 1, 9, 30), "EXPENSE", 4599, "USD", "Groceries"),
            new Transaction(UUID.randomUUID(), userId, LocalDateTime.of(2026, 12, 5, 17, 0), "INCOME", 250000, "USD", "Salary"),
            new Transaction(UUID.randomUUID(), userId, LocalDateTime.of(2026, 12, 10, 12, 15), "EXPENSE", 1250, "USD", "Dining")
    );

    @GetMapping
    List<Transaction> getTransactionList() {
        return transactionList;
    }
}
