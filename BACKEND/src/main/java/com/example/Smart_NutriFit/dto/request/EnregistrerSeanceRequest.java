package com.example.Smart_NutriFit.dto.request;

import com.example.Smart_NutriFit.entity.SourceSeance;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;

public record EnregistrerSeanceRequest(
        @NotNull(message = "L'identifiant de l'exercice est obligatoire")
        Long exerciceId,

        LocalDateTime dateHeure,

        @NotNull(message = "La durée en secondes est obligatoire")
        @Min(value = 0, message = "La durée doit être positive ou nulle")
        Integer dureeSecondes,

        @NotNull(message = "Le nombre total de répétitions est obligatoire")
        @Min(value = 0, message = "Les répétitions totales doivent être positives ou nulles")
        Integer repetitionsTotales,

        @NotNull(message = "Le nombre de répétitions valides est obligatoire")
        @Min(value = 0, message = "Les répétitions valides doivent être positives ou nulles")
        Integer repetitionsValides,

        @NotNull(message = "La source de la séance est obligatoire")
        SourceSeance source,

        @Valid
        List<ErreurPostureRequest> erreursPosture
) {
}
