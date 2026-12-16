package com.example.Smart_NutriFit.dto.response;

public record SportDashboardResponse(
        long seancesCetteSemaine,
        long dureeTotaleSemaineSecondes,
        long repetitionsTotalesSemaine,
        Double tauxReussiteMoyenSemainePourcent
) {
}
