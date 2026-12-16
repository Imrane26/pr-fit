package com.example.Smart_NutriFit.dto.response;

import java.time.LocalDateTime;

public record AvisResponse(
        Long id,
        Long gymId,
        String auteurPrenom,
        String auteurNom,
        Integer note,
        String commentaire,
        LocalDateTime dateCreation
) {
}
