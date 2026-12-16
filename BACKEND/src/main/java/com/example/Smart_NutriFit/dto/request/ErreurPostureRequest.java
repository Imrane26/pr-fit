package com.example.Smart_NutriFit.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ErreurPostureRequest(
        @NotBlank(message = "Le type d'erreur de posture est obligatoire")
        String typeErreur,

        @NotNull(message = "La fréquence est obligatoire")
        @Min(value = 1, message = "La fréquence doit être supérieure ou égale à 1")
        Integer frequence
) {
}
