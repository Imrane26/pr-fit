package com.example.Smart_NutriFit.controller;

import com.example.Smart_NutriFit.dto.request.UpdateUserRoleRequest;
import com.example.Smart_NutriFit.dto.response.AdminUserResponse;
import com.example.Smart_NutriFit.service.AdminUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/admin/users")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Administration Utilisateurs", description = "Gestion des comptes utilisateurs par l'administrateur")
public class AdminUserController {

    private final AdminUserService adminUserService;

    @Operation(summary = "Lister tous les utilisateurs (ADMIN)", description = "Retourne la liste des comptes utilisateurs sans les mots de passe.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Liste des utilisateurs récupérée"),
            @ApiResponse(responseCode = "403", description = "Accès refusé (rôle ADMIN requis)")
    })
    @GetMapping
    public ResponseEntity<List<AdminUserResponse>> listerUtilisateurs() {
        return ResponseEntity.ok(adminUserService.listerUtilisateurs());
    }

    @Operation(summary = "Modifier le rôle d'un utilisateur (ADMIN)", description = "Change le rôle d'un utilisateur (ROLE_USER ou ROLE_ADMIN).")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Rôle mis à jour avec succès"),
            @ApiResponse(responseCode = "400", description = "Tentative de modification de son propre rôle ou données invalides"),
            @ApiResponse(responseCode = "403", description = "Accès refusé (rôle ADMIN requis)"),
            @ApiResponse(responseCode = "404", description = "Utilisateur non trouvé")
    })
    @PutMapping("/{id}/role")
    public ResponseEntity<AdminUserResponse> modifierRole(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserRoleRequest request,
            @AuthenticationPrincipal UserDetails adminDetails
    ) {
        return ResponseEntity.ok(adminUserService.modifierRole(id, request, adminDetails.getUsername()));
    }

    @Operation(summary = "Désactiver un compte utilisateur (ADMIN)", description = "Désactive le compte (soft-delete : enabled = false) pour empêcher toute nouvelle connexion.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Compte désactivé avec succès"),
            @ApiResponse(responseCode = "400", description = "Tentative de désactivation de son propre compte"),
            @ApiResponse(responseCode = "403", description = "Accès refusé (rôle ADMIN requis)"),
            @ApiResponse(responseCode = "404", description = "Utilisateur non trouvé")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> desactiverUtilisateur(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails adminDetails
    ) {
        adminUserService.desactiverUtilisateur(id, adminDetails.getUsername());
        return ResponseEntity.noContent().build();
    }
}
