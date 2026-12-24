package com.finances.account.models.dtos;

import jakarta.validation.constraints.NotBlank;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public final class BankAccountDTO {

    private BankAccountDTO() {}

    public record Request(
            @NotBlank @Size(min=3, max=32) String name
    ) {}

    public record Response(
            UUID id,
            String name
    ) {}
}