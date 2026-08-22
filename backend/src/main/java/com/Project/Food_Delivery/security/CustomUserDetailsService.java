package com.Project.Food_Delivery.security;

import com.Project.Food_Delivery.entity.User;
import com.Project.Food_Delivery.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService
        implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(
            String email
    ) {

        if (email == null || email.trim().isEmpty()) {
            throw new UsernameNotFoundException(
                    "Email is required"
            );
        }

        String normalizedEmail =
                email.trim().toLowerCase();

        User user =
                userRepository
                        .findByEmail(normalizedEmail)
                        .orElseThrow(
                                () ->
                                        new UsernameNotFoundException(
                                                "User not found: "
                                                        + normalizedEmail
                                        )
                        );

        if (!Boolean.TRUE.equals(
                user.getEnabled()
        )) {
            throw new DisabledException(
                    "User account is disabled"
            );
        }

        if (user.getRole() == null) {
            throw new UsernameNotFoundException(
                    "User role is not configured"
            );
        }

        String role =
                user.getRole().name();

        List<SimpleGrantedAuthority> authorities =
                new ArrayList<>();

        authorities.add(
                new SimpleGrantedAuthority(
                        "ROLE_" + role
                )
        );

        authorities.add(
                new SimpleGrantedAuthority(
                        role
                )
        );

        return org.springframework.security.core.userdetails.User
                .withUsername(
                        user.getEmail()
                )
                .password(
                        user.getPassword()
                )
                .authorities(
                        authorities
                )
                .disabled(
                        !Boolean.TRUE.equals(
                                user.getEnabled()
                        )
                )
                .build();
    }
}