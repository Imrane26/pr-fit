package com.example.Smart_NutriFit.controller;

import com.example.Smart_NutriFit.dto.request.EnregistrerSeanceRequest;
import com.example.Smart_NutriFit.dto.response.ProgressionStatsResponse;
import com.example.Smart_NutriFit.dto.response.SeanceResponse;
import com.example.Smart_NutriFit.service.SeanceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/v1/seances")
@RequiredArgsConstructor
@Tag(name = "Séances", description = "Suivi des séances d'entraînement, erreurs de posture IA et statistiques de progression")
public class SeanceController {

    private final SeanceService seanceService;

    @Operation(summary = "Enregistrer une séance", description = "Enregistre une séance d'entraînement (manuelle ou via caméra IA) avec le bilan des erreurs de posture.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Séance enregistrée avec succès"),
            @ApiResponse(responseCode = "400", description = "Données invalides (ex: répétitions valides > répétitions totales)"),
            @ApiResponse(responseCode = "401", description = "Authentification requise"),
            @ApiResponse(responseCode = "404", description = "Exercice introuvable")
    })
    @PostMapping
    public ResponseEntity<SeanceResponse> enregistrerSeance(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody EnregistrerSeanceRequest request
    ) {
        // Le service IA (FastAPI / PoseNet) ou le client mobile appelle cet endpoint avec le JWT de l'utilisateur.
        SeanceResponse response = seanceService.enregistrerSeance(userDetails.getUsername(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Historique des séances", description = "Retourne les séances de l'utilisateur connecté, filtrables par exercice et plage de dates.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Historique récupéré avec succès"),
            @ApiResponse(responseCode = "401", description = "Authentification requise")
    })
    @GetMapping
    public ResponseEntity<List<SeanceResponse>> getHistoriqueSeances(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam(required = false) Long exerciceId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime debut,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fin
    ) {
        return ResponseEntity.ok(seanceService.getHistoriqueSeances(userDetails.getUsername(), exerciceId, debut, fin));
    }

    @Operation(summary = "Bilan de progression", description = "Calcule les statistiques globales de l'utilisateur (total séances, répétitions, taux de réussite moyen et erreurs fréquentes).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Statistiques calculées avec succès"),
            @ApiResponse(responseCode = "401", description = "Authentification requise")
    })
    @GetMapping("/stats")
    public ResponseEntity<ProgressionStatsResponse> getStatsProgression(
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        return ResponseEntity.ok(seanceService.getStatsProgression(userDetails.getUsername()));
    }

    @Operation(summary = "Détail d'une séance", description = "Retourne le détail d'une séance et ses erreurs de posture si elle appartient bien à l'utilisateur connecté.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Séance trouvée"),
            @ApiResponse(responseCode = "401", description = "Authentification requise"),
            @ApiResponse(responseCode = "404", description = "Séance non trouvée ou n'appartenant pas à l'utilisateur")
    })
    @GetMapping("/{id}")
    public ResponseEntity<SeanceResponse> getSeanceById(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(seanceService.getSeanceById(userDetails.getUsername(), id));
    }

    @Operation(summary = "Supprimer une séance", description = "Supprime une séance si elle appartient bien à l'utilisateur connecté.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Séance supprimée avec succès"),
            @ApiResponse(responseCode = "401", description = "Authentification requise"),
            @ApiResponse(responseCode = "404", description = "Séance non trouvée ou n'appartenant pas à l'utilisateur")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimerSeance(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id
    ) {
        seanceService.supprimerSeance(userDetails.getUsername(), id);
        return ResponseEntity.noContent().build();
    }
}
