package com.example.Smart_NutriFit.dto.response;

public record ErreurFrequenteResponse(
        String typeErreur,
        Long totalOccurrences
) {
}
