package com.finances.account.components.controllers;

import com.finances.account.components.services.TransactionService;
import com.finances.account.models.Transaction;
import com.finances.account.models.dtos.TransactionDTO;
import com.finances.account.utils.TransactionType;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;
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
    List<TransactionDTO.Response> getTransactionList(
            @RequestParam(required = false) YearMonth month,
            @RequestParam(required = false)TransactionType type) {
        return transactionService.findFilteredTransactions(month, type);
    }

    @GetMapping("/{id}")
    TransactionDTO.Response getTransaction(@PathVariable UUID id) {
        return transactionService.findTransactionById(id);
    }

    @PostMapping("/deposit")
    void createDeposit(@Valid @RequestBody TransactionDTO.Request req) {
        transactionService.addDepositTransaction(req);
    }

    @PostMapping("/withdraw")
    void createWithdraw(@Valid @RequestBody TransactionDTO.Request req) {
        transactionService.addWithdrawTransaction(req);
    }
}
