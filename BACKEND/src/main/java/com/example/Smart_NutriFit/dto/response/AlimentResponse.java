package com.example.Smart_NutriFit.dto.response;

import com.example.Smart_NutriFit.entity.SourceAliment;

public record AlimentResponse(
        Long id,
        String nom,
        Double caloriesPour100g,
        Double proteinesPour100g,
        Double glucidesPour100g,
        Double lipidesPour100g,
        SourceAliment source
) {
}
