package com.finances.user.models.dtos;

import java.util.UUID;

public class LoginDTO {
    private LoginDTO() {}

    public record Request(
            String username,
            String password
    ) { }

    public record Response(
            UUID id,
            String username,
            String email
    ) { }
}
