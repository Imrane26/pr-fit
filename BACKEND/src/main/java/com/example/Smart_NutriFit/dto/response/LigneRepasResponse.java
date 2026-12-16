package com.example.Smart_NutriFit.dto.response;

public record LigneRepasResponse(
        Long id,
        Long alimentId,
        String nomAliment,
        Double portionGrammes,
        Double indiceConfianceIA,
        Double calories,
        Double proteines,
        Double glucides,
        Double lipides
) {
}
