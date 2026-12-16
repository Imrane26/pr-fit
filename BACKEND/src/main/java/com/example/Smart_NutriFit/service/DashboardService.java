package com.example.Smart_NutriFit.service;

import com.example.Smart_NutriFit.dto.response.DashboardSummaryResponse;

public interface DashboardService {

    DashboardSummaryResponse getDashboardSummary(String email);
}
