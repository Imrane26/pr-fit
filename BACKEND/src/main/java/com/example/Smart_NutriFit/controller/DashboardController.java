package com.example.Smart_NutriFit.controller;

import com.example.Smart_NutriFit.dto.response.DashboardSummaryResponse;
import com.example.Smart_NutriFit.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
@Tag(name = "Dashboard", description = "Agrégation des statistiques nutritionnelles et sportives pour l'accueil")
public class DashboardController {

    private final DashboardService dashboardService;

    @Operation(
            summary = "Résumé du tableau de bord",
            description = "Retourne en un seul appel le bilan nutritionnel du jour, les statistiques sportives de la semaine et les 5 dernières activités."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Résumé récupéré avec succès"),
            @ApiResponse(responseCode = "401", description = "Authentification requise")
    })
    @GetMapping("/summary")
    public ResponseEntity<DashboardSummaryResponse> getDashboardSummary(
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        return ResponseEntity.ok(dashboardService.getDashboardSummary(userDetails.getUsername()));
    }
}
