package com.example.Smart_NutriFit.dto.response;

public record NutritionDashboardResponse(
        Double caloriesConsommeesAujourdhui,
        Integer objectifCalories,
        Double caloriesRestantes,
        Double pourcentageCalories,
        Double proteinesAujourdhui,
        Integer objectifProteines,
        Double glucidesAujourdhui,
        Integer objectifGlucides,
        Double lipidesAujourdhui,
        Integer objectifLipides
) {
}
