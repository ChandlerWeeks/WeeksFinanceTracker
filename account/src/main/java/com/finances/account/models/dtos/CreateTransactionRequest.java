package com.finances.account.models.dtos;

import com.finances.account.utils.TransactionCategory;
import com.finances.account.utils.TransactionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;
import java.util.UUID;

public record CreateTransactionRequest(
        @Positive int amount,
        @NotNull LocalDateTime transactionDate,
        @NotNull TransactionType type,
        @NotNull TransactionCategory category,
        @NotBlank String currency,
        @NotNull UUID bankAccountId
) { }