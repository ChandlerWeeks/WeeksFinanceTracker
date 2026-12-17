package com.finances.account.models.dtos;

import jakarta.validation.constraints.NotBlank;

import java.util.List;
import java.util.UUID;

public record CreateBankAccountRequest(
        @NotBlank String name
) { }