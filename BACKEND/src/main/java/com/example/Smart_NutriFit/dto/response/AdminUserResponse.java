package com.example.Smart_NutriFit.dto.response;

import com.example.Smart_NutriFit.entity.Role;

import java.time.LocalDateTime;

public record AdminUserResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        Role role,
        boolean enabled,
        LocalDateTime createdAt
) {
}
