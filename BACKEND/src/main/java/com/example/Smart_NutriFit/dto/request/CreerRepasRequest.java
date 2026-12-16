package com.example.Smart_NutriFit.dto.request;

import com.example.Smart_NutriFit.entity.TypeRepas;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

public record CreerRepasRequest(
        LocalDateTime dateHeure,

        @NotNull(message = "Le type de repas est obligatoire")
        TypeRepas typeRepas,

        @NotEmpty(message = "Le repas doit contenir au moins un aliment")
        @Valid
        List<LigneRepasRequest> lignes
) {
}
