package com.Project.Food_Delivery.dto;

import com.Project.Food_Delivery.entity.Role;
import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data @Builder
public class UserResponse {
    private Long id;
    private String name;
    private String email;
    private Role role;
    private Boolean enabled;
    private LocalDateTime createdAt;
}