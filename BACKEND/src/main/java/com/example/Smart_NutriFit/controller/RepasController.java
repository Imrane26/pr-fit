package com.example.Smart_NutriFit.controller;

import com.example.Smart_NutriFit.dto.request.CreerRepasRequest;
import com.example.Smart_NutriFit.dto.request.DetectionIARequest;
import com.example.Smart_NutriFit.dto.response.RepasResponse;
import com.example.Smart_NutriFit.service.RepasService;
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
@RequestMapping("/api/v1/repas")
@RequiredArgsConstructor
@Tag(name = "Repas", description = "Gestion des repas (saisie manuelle, détection IA et historique)")
public class RepasController {

    private final RepasService repasService;

    @Operation(summary = "Créer un repas manuellement", description = "Enregistre un repas saisi manuellement par l'utilisateur connecté et calcule ses totaux nutritionnels.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Repas créé avec succès"),
            @ApiResponse(responseCode = "400", description = "Données invalides"),
            @ApiResponse(responseCode = "401", description = "Authentification requise"),
            @ApiResponse(responseCode = "404", description = "Un des aliments spécifiés est introuvable")
    })
    @PostMapping
    public ResponseEntity<RepasResponse> creerRepasManuel(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody CreerRepasRequest request
    ) {
        RepasResponse response = repasService.creerRepasManuel(userDetails.getUsername(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Créer un repas depuis l'IA", description = "Enregistre un repas à partir des aliments détectés par l'IA (crée automatiquement un aliment IA_ESTIME si inconnu).")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Repas IA créé avec succès"),
            @ApiResponse(responseCode = "400", description = "Données invalides"),
            @ApiResponse(responseCode = "401", description = "Authentification requise")
    })
    @PostMapping("/ia-detection")
    public ResponseEntity<RepasResponse> creerRepasDepuisIA(
            @AuthenticationPrincipal UserDetails userDetails,
            @Valid @RequestBody DetectionIARequest request
    ) {
        // Le microservice FastAPI (détection d'image) appellera cet endpoint en relayant le JWT de l'utilisateur connecté.
        RepasResponse response = repasService.creerRepasDepuisIA(userDetails.getUsername(), request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Historique des repas", description = "Retourne la liste des repas de l'utilisateur connecté, triés du plus récent au plus ancien.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Historique récupéré avec succès"),
            @ApiResponse(responseCode = "401", description = "Authentification requise")
    })
    @GetMapping
    public ResponseEntity<List<RepasResponse>> getHistoriqueRepas(
            @AuthenticationPrincipal UserDetails userDetails
    ) {
        return ResponseEntity.ok(repasService.getHistoriqueRepas(userDetails.getUsername()));
    }

    @Operation(summary = "Détail d'un repas", description = "Retourne le détail d'un repas et ses lignes s'il appartient bien à l'utilisateur connecté.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Repas trouvé"),
            @ApiResponse(responseCode = "401", description = "Authentification requise"),
            @ApiResponse(responseCode = "404", description = "Repas non trouvé ou n'appartenant pas à l'utilisateur")
    })
    @GetMapping("/{id}")
    public ResponseEntity<RepasResponse> getRepasById(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(repasService.getRepasById(userDetails.getUsername(), id));
    }

    @Operation(summary = "Supprimer un repas", description = "Supprime un repas s'il appartient bien à l'utilisateur connecté.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Repas supprimé avec succès"),
            @ApiResponse(responseCode = "401", description = "Authentification requise"),
            @ApiResponse(responseCode = "404", description = "Repas non trouvé ou n'appartenant pas à l'utilisateur")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> supprimerRepas(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id
    ) {
        repasService.supprimerRepas(userDetails.getUsername(), id);
        return ResponseEntity.noContent().build();
    }
}
