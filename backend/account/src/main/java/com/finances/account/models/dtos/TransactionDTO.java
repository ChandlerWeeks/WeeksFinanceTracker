package com.finances.account.models.dtos;

import com.finances.account.utils.Currencies;
import com.finances.account.utils.TransactionCategory;
import com.finances.account.utils.TransactionType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;

import java.time.LocalDateTime;
import java.util.UUID;

public final class TransactionDTO {

    private TransactionDTO() {}

    // no transaction type because its captured in the HTTP method
    public record Request(
            @Positive int amount,
            @NotNull @PastOrPresent LocalDateTime transactionDate,
            @NotNull TransactionCategory category,
            @NotBlank Currencies currency,
            @NotNull UUID accountID
    ) {}

    public record Response(
            UUID id,
            int amount,
            LocalDateTime transactionDate,
            TransactionType type,
            TransactionCategory category,
            Currencies currency,
            UUID accountID
    ) {}
}