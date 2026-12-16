package com.example.Smart_NutriFit.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record LigneRepasRequest(
        @NotNull(message = "L'identifiant de l'aliment est obligatoire")
        Long alimentId,

        @NotNull(message = "La portion en grammes est obligatoire")
        @Positive(message = "La portion doit être strictement positive")
        Double portionGrammes
) {
}
