package com.example.Smart_NutriFit.dto.response;

import java.util.List;

public record DashboardSummaryResponse(
        String prenom,
        NutritionDashboardResponse nutrition,
        SportDashboardResponse sport,
        List<ActiviteRecenteResponse> dernieresActivites
) {
}
