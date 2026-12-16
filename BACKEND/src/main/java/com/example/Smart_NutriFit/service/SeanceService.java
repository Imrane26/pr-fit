package com.example.Smart_NutriFit.service;

import com.example.Smart_NutriFit.dto.request.EnregistrerSeanceRequest;
import com.example.Smart_NutriFit.dto.response.ProgressionStatsResponse;
import com.example.Smart_NutriFit.dto.response.SeanceResponse;

import java.time.LocalDateTime;
import java.util.List;

public interface SeanceService {

    SeanceResponse enregistrerSeance(String email, EnregistrerSeanceRequest request);

    List<SeanceResponse> getHistoriqueSeances(String email, Long exerciceId, LocalDateTime debut, LocalDateTime fin);

    SeanceResponse getSeanceById(String email, Long seanceId);

    void supprimerSeance(String email, Long seanceId);

    ProgressionStatsResponse getStatsProgression(String email);
}
