package com.example.Smart_NutriFit.controller;

import com.example.Smart_NutriFit.dto.request.AlimentRequest;
import com.example.Smart_NutriFit.dto.response.AlimentResponse;
import com.example.Smart_NutriFit.service.AlimentService;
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
@RequestMapping("/api/v1/aliments")
@RequiredArgsConstructor
@Tag(name = "Aliments", description = "Gestion du référentiel nutritionnel des aliments")
public class AlimentController {

    private final AlimentService alimentService;

    @Operation(summary = "Créer un aliment (ADMIN)", description = "Ajoute un nouvel aliment dans le référentiel nutritionnel.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Aliment créé avec succès"),
            @ApiResponse(responseCode = "400", description = "Données invalides ou aliment déjà existant"),
            @ApiResponse(responseCode = "403", description = "Accès refusé (rôle ADMIN requis)")
    })
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AlimentResponse> creerAliment(@Valid @RequestBody AlimentRequest request) {
        AlimentResponse response = alimentService.creerAliment(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @Operation(summary = "Modifier un aliment (ADMIN)", description = "Met à jour les informations et macros d'un aliment existant.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Aliment modifié avec succès"),
            @ApiResponse(responseCode = "400", description = "Données invalides ou nom déjà utilisé"),
            @ApiResponse(responseCode = "403", description = "Accès refusé (rôle ADMIN requis)"),
            @ApiResponse(responseCode = "404", description = "Aliment non trouvé")
    })
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AlimentResponse> modifierAliment(
            @PathVariable Long id,
            @Valid @RequestBody AlimentRequest request
    ) {
        return ResponseEntity.ok(alimentService.modifierAliment(id, request));
    }

    @Operation(summary = "Supprimer un aliment (ADMIN)", description = "Supprime un aliment du référentiel par son ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Aliment supprimé avec succès"),
            @ApiResponse(responseCode = "403", description = "Accès refusé (rôle ADMIN requis)"),
            @ApiResponse(responseCode = "404", description = "Aliment non trouvé")
    })
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> supprimerAliment(@PathVariable Long id) {
        alimentService.supprimerAliment(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Lister ou rechercher des aliments", description = "Retourne tous les aliments ou ceux correspondant au terme de recherche (autocomplétion).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste des aliments récupérée"),
            @ApiResponse(responseCode = "401", description = "Authentification requise")
    })
    @GetMapping
    public ResponseEntity<List<AlimentResponse>> listerAliments(
            @RequestParam(required = false) String recherche
    ) {
        return ResponseEntity.ok(alimentService.listerAliments(recherche));
    }

    @Operation(summary = "Consulter un aliment par ID", description = "Retourne le détail nutritionnel pour 100g d'un aliment.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Aliment trouvé"),
            @ApiResponse(responseCode = "401", description = "Authentification requise"),
            @ApiResponse(responseCode = "404", description = "Aliment non trouvé")
    })
    @GetMapping("/{id}")
    public ResponseEntity<AlimentResponse> getAlimentById(@PathVariable Long id) {
        return ResponseEntity.ok(alimentService.getAlimentById(id));
    }
}
