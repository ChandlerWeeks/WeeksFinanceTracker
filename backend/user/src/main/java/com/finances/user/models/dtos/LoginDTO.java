package com.finances.user.models.dtos;

public class LoginDTO {
    private LoginDTO() {}

    public record Request(
            String username,
            String password
    ) { }
}
