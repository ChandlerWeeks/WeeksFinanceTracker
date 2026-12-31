package com.finances.user.components.controllers;

import com.finances.user.components.services.UserService;
import com.finances.user.models.User;
import com.finances.user.models.dtos.LoginDTO;
import com.finances.user.models.dtos.RegistrationDTO;
import com.finances.user.security.CustomUserDetails;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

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
    public LoginDTO.Response login(
            @Valid @RequestBody LoginDTO.Request request,
            HttpServletRequest httpServletRequest,
            HttpServletResponse httpServletResponse
    ) {
        SecurityContext securityContext = SecurityContextHolder.getContext();
        HttpSessionSecurityContextRepository httpSessionSecurityContextRepository = new HttpSessionSecurityContextRepository();
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.username(),
                        request.password()
                )
        );
        securityContext.setAuthentication(authentication);
        SecurityContextHolder.setContext(securityContext);
        httpSessionSecurityContextRepository.saveContext(securityContext, httpServletRequest, httpServletResponse);

        if (!authentication.isAuthenticated()) {
            throw new RuntimeException("User unauthenticated! Yay");
        }

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();

        return new LoginDTO.Response(
                userDetails.getId(),
                userDetails.getUsername(),
                userDetails.getEmail()
        );
    }

    @PostMapping("/register")
    public void register(@Valid @RequestBody RegistrationDTO.Request request) {
        userService.registerUser(request);
    }

    @GetMapping("/me")
    public LoginDTO.Response logBackIn() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication != null && authentication.isAuthenticated()
                && !(authentication instanceof AnonymousAuthenticationToken)) {

            CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();

            return new LoginDTO.Response(
                    userDetails.getId(),
                    userDetails.getUsername(),
                    userDetails.getEmail()
            );
        } else {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }
    }
}
