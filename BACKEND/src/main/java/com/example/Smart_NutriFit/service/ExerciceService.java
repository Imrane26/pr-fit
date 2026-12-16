package com.example.Smart_NutriFit.service;

import com.example.Smart_NutriFit.dto.request.ExerciceRequest;
import com.example.Smart_NutriFit.dto.response.ExerciceResponse;
import com.example.Smart_NutriFit.entity.TypeExercice;

import java.util.List;

public interface ExerciceService {

    ExerciceResponse creerExercice(ExerciceRequest request);

    List<ExerciceResponse> listerExercices(TypeExercice typeExercice);

    ExerciceResponse getExerciceById(Long id);

    ExerciceResponse modifierExercice(Long id, ExerciceRequest request);

    void supprimerExercice(Long id);
}
