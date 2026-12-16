package com.example.Smart_NutriFit.service;

import com.example.Smart_NutriFit.dto.request.CreerRepasRequest;
import com.example.Smart_NutriFit.dto.request.DetectionIARequest;
import com.example.Smart_NutriFit.dto.response.RepasResponse;

import java.util.List;

public interface RepasService {

    RepasResponse creerRepasManuel(String email, CreerRepasRequest request);

    RepasResponse creerRepasDepuisIA(String email, DetectionIARequest request);

    List<RepasResponse> getHistoriqueRepas(String email);

    RepasResponse getRepasById(String email, Long repasId);

    void supprimerRepas(String email, Long repasId);
}
