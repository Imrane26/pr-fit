package com.example.Smart_NutriFit.dto.request;

import com.example.Smart_NutriFit.entity.Objectif;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

public record UpdateUserProfileRequest(
        @Pattern(regexp = ".*\\S.*", message = "Le prénom ne peut pas être vide")
        String firstName,

        @Pattern(regexp = ".*\\S.*", message = "Le nom ne peut pas être vide")
        String lastName,

        @Min(value = 10, message = "L'âge minimum est de 10 ans")
        @Max(value = 120, message = "L'âge maximum est de 120 ans")
        Integer age,

        @Positive(message = "La taille doit être un nombre positif")
        Double taille,

        @Positive(message = "Le poids doit être un nombre positif")
        Double poids,

        Objectif objectif
) {
}
