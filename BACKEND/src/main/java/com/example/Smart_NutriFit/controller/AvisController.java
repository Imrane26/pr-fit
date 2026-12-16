package com.example.Smart_NutriFit.controller;

import com.example.Smart_NutriFit.dto.request.AvisRequest;
import com.example.Smart_NutriFit.dto.response.AvisResponse;
import com.example.Smart_NutriFit.service.AvisService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/gyms/{gymId}/avis")
@RequiredArgsConstructor
@Tag(name = "Avis", description = "Gestion des notes et commentaires sur les salles de sport")
public class AvisController {

    private final AvisService avisService;

    @Operation(summary = "Publier un avis", description = "Permet à un utilisateur connecté de noter (1 à 5) et commenter une salle de sport. Recalcule automatiquement la note moyenne.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Avis publié avec succès"),
            @ApiResponse(responseCode = "400", description = "Données invalides ou avis déjà publié par cet utilisateur"),
            @ApiResponse(responseCode = "401", description = "Authentification requise"),
            @ApiResponse(responseCode = "404", description = "Salle de sport non trouvée")
    })
    @PostMapping
    public ResponseEntity<AvisResponse> posterAvis(
            @PathVariable Long gymId,
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody AvisRequest request
    ) {
        AvisResponse response = avisService.posterAvis(gymId, userDetails.getUsername(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Lister les avis d'une salle", description = "Retourne tous les avis d'une salle de sport, du plus récent au plus ancien (accès public).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste des avis récupérée"),
            @ApiResponse(responseCode = "404", description = "Salle de sport non trouvée")
    })
    @GetMapping
    public ResponseEntity<List<AvisResponse>> listerAvisParGym(@PathVariable Long gymId) {
        return ResponseEntity.ok(avisService.listerAvisParGym(gymId));
    }

    @Operation(summary = "Supprimer un avis", description = "Supprime un avis (autorisé pour l'auteur ou un ADMIN) et recalcule la note moyenne de la salle.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Avis supprimé avec succès"),
            @ApiResponse(responseCode = "401", description = "Authentification requise"),
            @ApiResponse(responseCode = "403", description = "Accès refusé (ni auteur ni ADMIN)"),
            @ApiResponse(responseCode = "404", description = "Avis ou salle non trouvé")
    })
    @DeleteMapping("/{avisId}")
    public ResponseEntity<Void> supprimerAvis(
            @PathVariable Long gymId,
            @PathVariable Long avisId,
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        avisService.supprimerAvis(gymId, avisId, userDetails.getUsername());
        return ResponseEntity.noContent().build();
    }
}
