package com.example.Smart_NutriFit.service;

import com.example.Smart_NutriFit.dto.request.EnregistrerSeanceRequest;
import com.example.Smart_NutriFit.dto.request.ErreurPostureRequest;
import com.example.Smart_NutriFit.dto.response.ErreurFrequenteResponse;
import com.example.Smart_NutriFit.dto.response.ErreurPostureResponse;
import com.example.Smart_NutriFit.dto.response.ProgressionStatsResponse;
import com.example.Smart_NutriFit.dto.response.SeanceResponse;
import com.example.Smart_NutriFit.entity.ErreurPosture;
import com.example.Smart_NutriFit.entity.Exercice;
import com.example.Smart_NutriFit.entity.Seance;
import com.example.Smart_NutriFit.entity.User;
import com.example.Smart_NutriFit.exception.ResourceNotFoundException;
import com.example.Smart_NutriFit.repository.ErreurPostureRepository;
import com.example.Smart_NutriFit.repository.ExerciceRepository;
import com.example.Smart_NutriFit.repository.SeanceRepository;
import com.example.Smart_NutriFit.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SeanceServiceImpl implements SeanceService {

    private final SeanceRepository seanceRepository;
    private final ExerciceRepository exerciceRepository;
    private final ErreurPostureRepository erreurPostureRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public SeanceResponse enregistrerSeance(String email, EnregistrerSeanceRequest request) {
        if (request.repetitionsValides() > request.repetitionsTotales()) {
            throw new IllegalArgumentException(
                    "Le nombre de répétitions valides (" + request.repetitionsValides()
                            + ") ne peut pas dépasser le nombre total de répétitions (" + request.repetitionsTotales() + ")."
            );
        }

        User user = trouverUtilisateurParEmail(email);
        Exercice exercice = exerciceRepository.findById(request.exerciceId())
                .orElseThrow(() -> new ResourceNotFoundException("Exercice non trouvé avec l'id : " + request.exerciceId()));

        Seance seance = Seance.builder()
                .user(user)
                .exercice(exercice)
                .dateHeure(request.dateHeure() != null ? request.dateHeure() : LocalDateTime.now())
                .dureeSecondes(request.dureeSecondes())
                .repetitionsTotales(request.repetitionsTotales())
                .repetitionsValides(request.repetitionsValides())
                .source(request.source())
                .build();

        if (request.erreursPosture() != null) {
            for (ErreurPostureRequest errReq : request.erreursPosture()) {
                ErreurPosture erreur = ErreurPosture.builder()
                        .typeErreur(errReq.typeErreur().trim())
                        .frequence(errReq.frequence())
                        .build();
                seance.ajouterErreur(erreur);
            }
        }

        return mapToResponse(seanceRepository.save(seance));
    }

    @Override
    @Transactional(readOnly = true)
    public List<SeanceResponse> getHistoriqueSeances(String email, Long exerciceId, LocalDateTime debut, LocalDateTime fin) {
        User user = trouverUtilisateurParEmail(email);

        List<Seance> seances;
        if (debut != null && fin != null) {
            seances = seanceRepository.findByUserIdAndDateHeureBetweenOrderByDateHeureDesc(user.getId(), debut, fin);
        } else if (exerciceId != null) {
            seances = seanceRepository.findByUserIdAndExerciceIdOrderByDateHeureAsc(user.getId(), exerciceId);
        } else {
            seances = seanceRepository.findByUserIdOrderByDateHeureDesc(user.getId());
        }

        return seances.stream()
                .filter(seance -> exerciceId == null || seance.getExercice().getId().equals(exerciceId))
                .filter(seance -> debut == null || !seance.getDateHeure().isBefore(debut))
                .filter(seance -> fin == null || !seance.getDateHeure().isAfter(fin))
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public SeanceResponse getSeanceById(String email, Long seanceId) {
        User user = trouverUtilisateurParEmail(email);
        Seance seance = seanceRepository.findByIdAndUserId(seanceId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Séance non trouvée avec l'id : " + seanceId));
        return mapToResponse(seance);
    }

    @Override
    @Transactional
    public void supprimerSeance(String email, Long seanceId) {
        User user = trouverUtilisateurParEmail(email);
        Seance seance = seanceRepository.findByIdAndUserId(seanceId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Séance non trouvée avec l'id : " + seanceId));
        seanceRepository.delete(seance);
    }

    @Override
    @Transactional(readOnly = true)
    public ProgressionStatsResponse getStatsProgression(String email) {
        User user = trouverUtilisateurParEmail(email);
        List<Seance> seances = seanceRepository.findByUserIdOrderByDateHeureDesc(user.getId());

        long totalSeances = seances.size();
        long dureeTotaleSecondes = 0;
        long totalRepetitions = 0;
        long totalRepetitionsValides = 0;

        for (Seance seance : seances) {
            dureeTotaleSecondes += seance.getDureeSecondes();
            totalRepetitions += seance.getRepetitionsTotales();
            totalRepetitionsValides += seance.getRepetitionsValides();
        }

        Double tauxReussiteMoyen = calculerTauxReussite(totalRepetitionsValides, totalRepetitions);

        List<ErreurFrequenteResponse> erreursFrequentes = erreurPostureRepository
                .findErreursFrequentesByUserId(user.getId())
                .stream()
                .map(row -> new ErreurFrequenteResponse(
                        (String) row[0],
                        ((Number) row[1]).longValue()
                ))
                .toList();

        return new ProgressionStatsResponse(
                totalSeances,
                dureeTotaleSecondes,
                totalRepetitions,
                totalRepetitionsValides,
                tauxReussiteMoyen,
                erreursFrequentes
        );
    }

    private Double calculerTauxReussite(long repetitionsValides, long repetitionsTotales) {
        if (repetitionsTotales == 0) {
            return 0.0;
        }
        double taux = ((double) repetitionsValides / repetitionsTotales) * 100.0;
        return Math.round(taux * 100.0) / 100.0;
    }

    private User trouverUtilisateurParEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé avec l'email : " + email));
    }

    private SeanceResponse mapToResponse(Seance seance) {
        List<ErreurPostureResponse> erreurs = seance.getErreursPosture()
                .stream()
                .map(err -> new ErreurPostureResponse(err.getId(), err.getTypeErreur(), err.getFrequence()))
                .toList();

        return new SeanceResponse(
                seance.getId(),
                seance.getExercice().getId(),
                seance.getExercice().getNom(),
                seance.getDateHeure(),
                seance.getDureeSecondes(),
                seance.getRepetitionsTotales(),
                seance.getRepetitionsValides(),
                calculerTauxReussite(seance.getRepetitionsValides(), seance.getRepetitionsTotales()),
                seance.getSource(),
                erreurs
        );
    }
}
