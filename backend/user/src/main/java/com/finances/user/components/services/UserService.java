package com.finances.user.components.services;

import com.finances.user.components.repositories.UserRepository;
import com.finances.user.models.User;
import com.finances.user.models.dtos.RegistrationDTO;
import com.finances.user.utils.PasswordConfig;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private UserRepository userRepository;
    private PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public void registerUser(RegistrationDTO.Request request) {
        if (userRepository.existsByUsername(
                request.username())) {
            throw new RuntimeException(
                    "Username already exists");
        }

        if (userRepository.existsByEmail(
                request.email())) {
            throw new RuntimeException(
                    "Email already exists");
        }

        User user = new User();

        user.setUsername(request.username());
        user.setEmail(request.email());

        user.setPassword(
                passwordEncoder.encode(request.password()));

        userRepository.save(user);
    }
}
