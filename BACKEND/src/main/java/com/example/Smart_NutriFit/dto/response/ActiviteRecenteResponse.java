package com.example.Smart_NutriFit.dto.response;

import java.time.LocalDateTime;

public record ActiviteRecenteResponse(
        String type,
        Long id,
        String titre,
        LocalDateTime dateHeure
) {
}
