package com.Project.Food_Delivery.service;

import com.Project.Food_Delivery.dto.AuthResponse;
import com.Project.Food_Delivery.dto.LoginRequest;
import com.Project.Food_Delivery.dto.RegisterRequest;
import com.Project.Food_Delivery.dto.UserResponse;
import com.Project.Food_Delivery.entity.User;
import com.Project.Food_Delivery.exception.ResourceAlreadyExistsException;
import com.Project.Food_Delivery.repository.UserRepository;
import com.Project.Food_Delivery.security.JwtService;

import lombok.RequiredArgsConstructor;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final AuthenticationManager authenticationManager;

    private final JwtService jwtService;

    public AuthResponse register(
            RegisterRequest request
    ) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Registration request is required"
            );
        }

        String email =
                request.getEmail()
                        .trim()
                        .toLowerCase();

        if (
                userRepository.existsByEmail(
                        email
                )
        ) {
            throw new ResourceAlreadyExistsException(
                    "Email is already registered"
            );
        }

        if (request.getRole() == null) {
            throw new IllegalArgumentException(
                    "User role is required"
            );
        }

        User saved =
                userRepository.save(
                        User.builder()
                                .name(
                                        request
                                                .getName()
                                                .trim()
                                )
                                .email(email)
                                .password(
                                        passwordEncoder.encode(
                                                request
                                                        .getPassword()
                                        )
                                )
                                .role(
                                        request.getRole()
                                )
                                .enabled(true)
                                .build()
                );

        UserDetails details =
                org.springframework.security.core.userdetails.User
                        .withUsername(
                                saved.getEmail()
                        )
                        .password(
                                saved.getPassword()
                        )
                        .authorities(
                                "ROLE_" +
                                        saved.getRole().name(),
                                saved.getRole().name()
                        )
                        .build();

        return AuthResponse.builder()
                .token(
                        jwtService.generateToken(
                                details
                        )
                )
                .tokenType("Bearer")
                .user(
                        toResponse(saved)
                )
                .build();
    }

    public AuthResponse login(
            LoginRequest request
    ) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Login request is required"
            );
        }

        String email =
                request.getEmail()
                        .trim()
                        .toLowerCase();

        Authentication authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                email,
                                request.getPassword()
                        )
                );

        UserDetails details =
                (UserDetails)
                        authentication.getPrincipal();

        User user =
                userRepository
                        .findByEmail(email)
                        .orElseThrow(
                                () ->
                                        new IllegalArgumentException(
                                                "User not found"
                                        )
                        );

        return AuthResponse.builder()
                .token(
                        jwtService.generateToken(
                                details
                        )
                )
                .tokenType("Bearer")
                .user(
                        toResponse(user)
                )
                .build();
    }

    private UserResponse toResponse(
            User user
    ) {

        return UserResponse.builder()
                .id(
                        user.getId()
                )
                .name(
                        user.getName()
                )
                .email(
                        user.getEmail()
                )
                .role(
                        user.getRole()
                )
                .enabled(
                        user.getEnabled()
                )
                .createdAt(
                        user.getCreatedAt()
                )
                .build();
    }
}