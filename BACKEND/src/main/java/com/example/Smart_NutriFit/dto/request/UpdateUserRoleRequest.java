package com.example.Smart_NutriFit.dto.request;

import com.example.Smart_NutriFit.entity.Role;
import jakarta.validation.constraints.NotNull;

public record UpdateUserRoleRequest(
        @NotNull(message = "Le rôle est obligatoire")
        Role role
) {
}
