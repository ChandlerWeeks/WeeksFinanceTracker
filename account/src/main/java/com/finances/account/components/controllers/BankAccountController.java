package com.finances.account.components.controllers;

import com.finances.account.models.BankAccount;
import com.finances.account.models.Transaction;
import com.finances.account.utils.TransactionCategory;
import com.finances.account.utils.TransactionType;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RequestMapping("/accounts")
@RestController
public class BankAccountController {
    @GetMapping
    List<BankAccount> getAccounts() {
        return null;
    }

    @GetMapping("/{id}")
    BankAccount getAccount(@PathVariable UUID id) {
        return null;
    }
}
