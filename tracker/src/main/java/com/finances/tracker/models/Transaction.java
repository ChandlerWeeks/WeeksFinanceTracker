package com.finances.tracker.models;

import jakarta.validation.constraints.*;

import java.time.LocalDateTime;
import java.util.UUID;

public record Transaction(
        @NotNull UUID id,
        UUID userId,
        LocalDateTime transactionDate,
        String type,
        int amount,
        String currency,
        String category
) { }
