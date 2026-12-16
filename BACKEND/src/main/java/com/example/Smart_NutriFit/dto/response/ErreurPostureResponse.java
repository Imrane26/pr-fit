package com.example.Smart_NutriFit.dto.response;

public record ErreurPostureResponse(
        Long id,
        String typeErreur,
        Integer frequence
) {
}
