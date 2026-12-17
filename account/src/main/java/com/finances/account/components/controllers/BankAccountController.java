package com.finances.account.components.controllers;

import com.finances.account.components.services.BankAccountService;
import com.finances.account.models.BankAccount;
import com.finances.account.models.Transaction;
import com.finances.account.models.dtos.CreateBankAccountRequest;
import com.finances.account.utils.TransactionCategory;
import com.finances.account.utils.TransactionType;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@RequestMapping("/accounts")
@RestController
public class BankAccountController {
    private BankAccountService bankAccountService;

    public BankAccountController(BankAccountService bankAccountService) {
        this.bankAccountService = bankAccountService;
    }

    @GetMapping
    public List<BankAccount> getAccounts() {
        return null;
    }

    @GetMapping("/{id}")
    public BankAccount getAccount(@PathVariable UUID id) {
        return null;
    }

    @PostMapping("/create")
    public void createAccount(@Valid @RequestBody CreateBankAccountRequest req) {
        bankAccountService.createBankAccount(req);
    }
}
