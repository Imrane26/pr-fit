package com.example.Smart_NutriFit.service;

import com.example.Smart_NutriFit.dto.request.AvisRequest;
import com.example.Smart_NutriFit.dto.response.AvisResponse;

import java.util.List;

public interface AvisService {

    AvisResponse posterAvis(Long gymId, String email, AvisRequest request);

    List<AvisResponse> listerAvisParGym(Long gymId);

    void supprimerAvis(Long gymId, Long avisId, String email);
}
