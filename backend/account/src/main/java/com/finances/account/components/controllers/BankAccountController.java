package com.finances.account.components.controllers;

import com.finances.account.components.services.BankAccountService;
import com.finances.account.models.dtos.BankAccountDTO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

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
    public List<BankAccountDTO.Response> getAccounts() {
        return bankAccountService.getBankAccounts();
    }

    @GetMapping("/{id}")
    public BankAccountDTO.Response getAccount(@PathVariable UUID id) {
        return bankAccountService.getBankAccountById(id);
    }

    @PostMapping("/create")
    public void createAccount(@Valid @RequestBody BankAccountDTO.Request req) {
        bankAccountService.createBankAccount(req);
    }
}
