package com.Project.Food_Delivery.controller;

import com.Project.Food_Delivery.dto.UserResponse;
import com.Project.Food_Delivery.entity.User;
import com.Project.Food_Delivery.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    private final UserRepository userRepository;

    @GetMapping("/me")
    UserResponse me(Authentication authentication) {
        User u = userRepository.findByEmail(authentication.getName()).orElseThrow();
        return UserResponse.builder().id(u.getId()).name(u.getName()).email(u.getEmail())
                .role(u.getRole()).enabled(u.getEnabled()).createdAt(u.getCreatedAt()).build();
    }
}