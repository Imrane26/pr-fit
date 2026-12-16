package com.example.Smart_NutriFit.dto.request;

import com.example.Smart_NutriFit.entity.SourceAliment;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record AlimentRequest(
        @NotBlank(message = "Le nom de l'aliment est obligatoire")
        String nom,

        @NotNull(message = "Les calories pour 100g sont obligatoires")
        @PositiveOrZero(message = "Les calories doivent être positives ou nulles")
        Double caloriesPour100g,

        @NotNull(message = "Les protéines pour 100g sont obligatoires")
        @PositiveOrZero(message = "Les protéines doivent être positives ou nulles")
        Double proteinesPour100g,

        @NotNull(message = "Les glucides pour 100g sont obligatoires")
        @PositiveOrZero(message = "Les glucides doivent être positifs ou nuls")
        Double glucidesPour100g,

        @NotNull(message = "Les lipides pour 100g sont obligatoires")
        @PositiveOrZero(message = "Les lipides doivent être positifs ou nuls")
        Double lipidesPour100g,

        @NotNull(message = "La source de l'aliment est obligatoire")
        SourceAliment source
) {
}
