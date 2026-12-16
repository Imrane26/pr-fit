package com.example.Smart_NutriFit.dto.response;

import com.example.Smart_NutriFit.entity.TypeExercice;

public record ExerciceResponse(
        Long id,
        String nom,
        String description,
        String seuilsAngulaires,
        TypeExercice typeExercice
) {
}
