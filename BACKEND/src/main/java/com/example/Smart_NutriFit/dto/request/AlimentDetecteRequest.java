package com.example.Smart_NutriFit.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

/**
 * Aliment détecté par l'IA de reconnaissance de repas.
 * Les valeurs nutritionnelles pour 100 g sont facultatives : quand l'analyse les fournit
 * (table Ciqual), elles servent à créer l'aliment inconnu avec ses vraies valeurs au lieu de 0.
 */
public record AlimentDetecteRequest(
        @NotBlank(message = "Le nom de l'aliment détecté est obligatoire")
        String nomAliment,

        @NotNull(message = "La portion estimée en grammes est obligatoire")
        @Positive(message = "La portion doit être strictement positive")
        Double portionGrammes,

        @NotNull(message = "L'indice de confiance IA est obligatoire")
        @DecimalMin(value = "0.0", message = "L'indice de confiance doit être supérieur ou égal à 0.0")
        @DecimalMax(value = "1.0", message = "L'indice de confiance doit être inférieur ou égal à 1.0")
        Double indiceConfianceIA,

        @PositiveOrZero(message = "Les calories doivent être positives ou nulles")
        Double caloriesPour100g,

        @PositiveOrZero(message = "Les protéines doivent être positives ou nulles")
        Double proteinesPour100g,

        @PositiveOrZero(message = "Les glucides doivent être positifs ou nuls")
        Double glucidesPour100g,

        @PositiveOrZero(message = "Les lipides doivent être positifs ou nuls")
        Double lipidesPour100g
) {
    /** Forme courte, sans valeurs nutritionnelles (compatibilité). */
    public AlimentDetecteRequest(String nomAliment, Double portionGrammes, Double indiceConfianceIA) {
        this(nomAliment, portionGrammes, indiceConfianceIA, null, null, null, null);
    }

    /** Vrai si l'analyse a fourni les quatre valeurs nutritionnelles. */
    public boolean aValeursNutritionnelles() {
        return caloriesPour100g != null && proteinesPour100g != null
                && glucidesPour100g != null && lipidesPour100g != null;
    }
}
