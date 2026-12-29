package com.finances.user.models.dtos;

public class RegistrationDTO {
    private RegistrationDTO() {}

    public record Request(
            String username,
            String email,
            String password
    ) { }
}
