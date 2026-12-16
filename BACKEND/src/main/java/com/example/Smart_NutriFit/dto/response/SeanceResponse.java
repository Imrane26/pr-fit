package com.example.Smart_NutriFit.dto.response;

import com.example.Smart_NutriFit.entity.SourceSeance;

import java.time.LocalDateTime;
import java.util.List;

public record SeanceResponse(
        Long id,
        Long exerciceId,
        String nomExercice,
        LocalDateTime dateHeure,
        Integer dureeSecondes,
        Integer repetitionsTotales,
        Integer repetitionsValides,
        Double tauxReussitePourcent,
        SourceSeance source,
        List<ErreurPostureResponse> erreursPosture
) {
}
