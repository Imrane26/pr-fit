package com.example.Smart_NutriFit.controller;

import com.example.Smart_NutriFit.dto.request.ExerciceRequest;
import com.example.Smart_NutriFit.dto.response.ExerciceResponse;
import com.example.Smart_NutriFit.entity.TypeExercice;
import com.example.Smart_NutriFit.service.ExerciceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/exercices")
@RequiredArgsConstructor
@Tag(name = "Exercices", description = "Gestion du catalogue d'exercices et des seuils angulaires IA")
public class ExerciceController {

    private final ExerciceService exerciceService;

    @Operation(summary = "Créer un exercice (ADMIN)", description = "Ajoute un nouvel exercice avec ses seuils angulaires de référence pour l'IA.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Exercice créé avec succès"),
            @ApiResponse(responseCode = "400", description = "Données invalides ou exercice déjà existant"),
            @ApiResponse(responseCode = "403", description = "Accès refusé (rôle ADMIN requis)")
    })
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ExerciceResponse> creerExercice(@Valid @RequestBody ExerciceRequest request) {
        ExerciceResponse response = exerciceService.creerExercice(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Modifier un exercice (ADMIN)", description = "Met à jour les informations ou les seuils angulaires d'un exercice existant.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Exercice modifié avec succès"),
            @ApiResponse(responseCode = "400", description = "Données invalides ou nom déjà utilisé"),
            @ApiResponse(responseCode = "403", description = "Accès refusé (rôle ADMIN requis)"),
            @ApiResponse(responseCode = "404", description = "Exercice non trouvé")
    })
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ExerciceResponse> modifierExercice(
            @PathVariable Long id,
            @Valid @RequestBody ExerciceRequest request
    ) {
        return ResponseEntity.ok(exerciceService.modifierExercice(id, request));
    }

    @Operation(summary = "Supprimer un exercice (ADMIN)", description = "Supprime un exercice du catalogue par son ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Exercice supprimé avec succès"),
            @ApiResponse(responseCode = "403", description = "Accès refusé (rôle ADMIN requis)"),
            @ApiResponse(responseCode = "404", description = "Exercice non trouvé")
    })
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> supprimerExercice(@PathVariable Long id) {
        exerciceService.supprimerExercice(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Lister les exercices", description = "Retourne tous les exercices ou ceux filtrés par typeExercice.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste des exercices récupérée"),
            @ApiResponse(responseCode = "401", description = "Authentification requise")
    })
    @GetMapping
    public ResponseEntity<List<ExerciceResponse>> listerExercices(
            @RequestParam(required = false) TypeExercice typeExercice
    ) {
        return ResponseEntity.ok(exerciceService.listerExercices(typeExercice));
    }

    @Operation(summary = "Consulter un exercice par ID", description = "Retourne le détail d'un exercice et ses seuils angulaires.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Exercice trouvé"),
            @ApiResponse(responseCode = "401", description = "Authentification requise"),
            @ApiResponse(responseCode = "404", description = "Exercice non trouvé")
    })
    @GetMapping("/{id}")
    public ResponseEntity<ExerciceResponse> getExerciceById(@PathVariable Long id) {
        return ResponseEntity.ok(exerciceService.getExerciceById(id));
    }
}
