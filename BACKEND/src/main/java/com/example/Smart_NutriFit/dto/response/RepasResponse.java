package com.example.Smart_NutriFit.dto.response;

import com.example.Smart_NutriFit.entity.SourceRepas;
import com.example.Smart_NutriFit.entity.TypeRepas;

import java.time.LocalDateTime;
import java.util.List;

public record RepasResponse(
        Long id,
        LocalDateTime dateHeure,
        TypeRepas typeRepas,
        SourceRepas source,
        Double totalCalories,
        Double totalProteines,
        Double totalGlucides,
        Double totalLipides,
        List<LigneRepasResponse> lignes
) {
}
