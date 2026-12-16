package com.example.Smart_NutriFit.dto.response;

import java.util.List;

public record ProgressionStatsResponse(
        long totalSeances,
        long dureeTotaleSecondes,
        long totalRepetitions,
        long totalRepetitionsValides,
        Double tauxReussiteMoyenPourcent,
        List<ErreurFrequenteResponse> erreursFrequentes
) {
}
