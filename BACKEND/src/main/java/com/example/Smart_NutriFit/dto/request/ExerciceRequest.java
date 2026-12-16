package com.example.Smart_NutriFit.dto.request;

import com.example.Smart_NutriFit.entity.TypeExercice;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ExerciceRequest(
        @NotBlank(message = "Le nom de l'exercice est obligatoire")
        String nom,

        String description,

        String seuilsAngulaires,

        @NotNull(message = "Le type d'exercice est obligatoire")
        TypeExercice typeExercice
) {
}
