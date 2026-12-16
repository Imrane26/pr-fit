package com.example.Smart_NutriFit.service;

import com.example.Smart_NutriFit.dto.request.AlimentRequest;
import com.example.Smart_NutriFit.dto.response.AlimentResponse;

import java.util.List;

public interface AlimentService {

    AlimentResponse creerAliment(AlimentRequest request);

    List<AlimentResponse> listerAliments(String recherche);

    AlimentResponse getAlimentById(Long id);

    AlimentResponse modifierAliment(Long id, AlimentRequest request);

    void supprimerAliment(Long id);
}
