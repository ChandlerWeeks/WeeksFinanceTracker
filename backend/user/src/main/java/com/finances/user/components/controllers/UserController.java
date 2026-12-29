package com.finances.user.components.controllers;

import com.finances.user.components.services.UserService;
import com.finances.user.models.User;
import com.finances.user.models.dtos.LoginDTO;
import com.finances.user.models.dtos.RegistrationDTO;
import jakarta.validation.Valid;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.authentication.AuthenticationManager;

@RequestMapping("/auth")
@RestController
public class UserController {

    private final UserService userService;
    private final AuthenticationManager authenticationManager;

    public UserController(UserService userService, AuthenticationManager authenticationManager) {
        this.userService = userService;
        this.authenticationManager = authenticationManager;
    }

    @PostMapping("/login")
    public void login(@Valid @RequestBody LoginDTO.Request request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.username(),
                        request.password()
                )
        );
    }

    @PostMapping("/register")
    public void register(@Valid @RequestBody RegistrationDTO.Request request) {
        userService.registerUser(request);
    }
}
