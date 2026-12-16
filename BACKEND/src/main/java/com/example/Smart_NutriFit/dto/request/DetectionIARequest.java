package com.example.Smart_NutriFit.dto.request;

import com.example.Smart_NutriFit.entity.SourceRepas;
import com.example.Smart_NutriFit.entity.TypeRepas;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

public record DetectionIARequest(
        LocalDateTime dateHeure,

        @NotNull(message = "Le type de repas est obligatoire")
        TypeRepas typeRepas,

        @NotEmpty(message = "Au moins un aliment détecté est requis")
        @Valid
        List<AlimentDetecteRequest> alimentsDetectes,

        /** Facultatif : IA (photo analysée, par défaut) ou MANUEL (saisie manuelle avec valeurs Ciqual). */
        SourceRepas source
) {
    /** Forme courte, sans source (compatibilité) : source IA. */
    public DetectionIARequest(LocalDateTime dateHeure, TypeRepas typeRepas, List<AlimentDetecteRequest> alimentsDetectes) {
        this(dateHeure, typeRepas, alimentsDetectes, null);
    }
}
