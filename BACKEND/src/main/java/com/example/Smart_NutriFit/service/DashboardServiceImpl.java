package com.example.Smart_NutriFit.service;

import com.example.Smart_NutriFit.dto.response.*;
import com.example.Smart_NutriFit.entity.Repas;
import com.example.Smart_NutriFit.entity.Seance;
import com.example.Smart_NutriFit.entity.User;
import com.example.Smart_NutriFit.exception.ResourceNotFoundException;
import com.example.Smart_NutriFit.repository.RepasRepository;
import com.example.Smart_NutriFit.repository.SeanceRepository;
import com.example.Smart_NutriFit.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final UserRepository userRepository;
    private final NutritionService nutritionService;
    private final RepasRepository repasRepository;
    private final SeanceRepository seanceRepository;

    @Override
    @Transactional(readOnly = true)
    public DashboardSummaryResponse getDashboardSummary(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé avec l'email : " + email));

        NutritionDashboardResponse nutrition = construireResumeNutrition(user.getId(), email);
        SportDashboardResponse sport = construireResumeSport(user.getId());
        List<ActiviteRecenteResponse> dernieresActivites = construireDernieresActivites(user.getId());

        return new DashboardSummaryResponse(
                user.getFirstName(),
                nutrition,
                sport,
                dernieresActivites
        );
    }

    private NutritionDashboardResponse construireResumeNutrition(Long userId, String email) {
        NutritionPlanResponse plan = nutritionService.calculatePlanForUser(email);

        LocalDate aujourdHui = LocalDate.now();
        LocalDateTime debutJour = aujourdHui.atStartOfDay();
        LocalDateTime finJour = aujourdHui.atTime(LocalTime.MAX);

        List<Repas> repasDuJour = repasRepository
                .findByUserIdAndDateHeureBetweenOrderByDateHeureAsc(userId, debutJour, finJour);

        double calories = 0.0;
        double proteines = 0.0;
        double glucides = 0.0;
        double lipides = 0.0;

        for (Repas repas : repasDuJour) {
            calories += repas.getTotalCalories();
            proteines += repas.getTotalProteines();
            glucides += repas.getTotalGlucides();
            lipides += repas.getTotalLipides();
        }

        int objectifCalories = plan.getTargetCalories();
        double caloriesRestantes = Math.max(0.0, objectifCalories - calories);
        double pourcentageCalories = objectifCalories > 0
                ? arrondir((calories / objectifCalories) * 100.0)
                : 0.0;

        return new NutritionDashboardResponse(
                arrondir(calories),
                objectifCalories,
                arrondir(caloriesRestantes),
                pourcentageCalories,
                arrondir(proteines),
                plan.getTargetProteins(),
                arrondir(glucides),
                plan.getTargetCarbs(),
                arrondir(lipides),
                plan.getTargetFats()
        );
    }

    private SportDashboardResponse construireResumeSport(Long userId) {
        LocalDate aujourdHui = LocalDate.now();
        LocalDateTime debutSemaine = aujourdHui.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).atStartOfDay();
        LocalDateTime finSemaine = aujourdHui.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY)).atTime(LocalTime.MAX);

        List<Seance> seancesSemaine = seanceRepository
                .findByUserIdAndDateHeureBetweenOrderByDateHeureDesc(userId, debutSemaine, finSemaine);

        long dureeTotale = 0;
        long totalReps = 0;
        long totalRepsValides = 0;

        for (Seance seance : seancesSemaine) {
            dureeTotale += seance.getDureeSecondes();
            totalReps += seance.getRepetitionsTotales();
            totalRepsValides += seance.getRepetitionsValides();
        }

        double tauxReussite = totalReps > 0
                ? arrondir(((double) totalRepsValides / totalReps) * 100.0)
                : 0.0;

        return new SportDashboardResponse(
                seancesSemaine.size(),
                dureeTotale,
                totalReps,
                tauxReussite
        );
    }

    private List<ActiviteRecenteResponse> construireDernieresActivites(Long userId) {
        Stream<ActiviteRecenteResponse> fluxRepas = repasRepository
                .findTop5ByUserIdOrderByDateHeureDesc(userId)
                .stream()
                .map(repas -> new ActiviteRecenteResponse(
                        "REPAS",
                        repas.getId(),
                        repas.getTypeRepas().name() + " (" + Math.round(repas.getTotalCalories()) + " kcal)",
                        repas.getDateHeure()
                ));

        Stream<ActiviteRecenteResponse> fluxSeances = seanceRepository
                .findTop5ByUserIdOrderByDateHeureDesc(userId)
                .stream()
                .map(seance -> new ActiviteRecenteResponse(
                        "SEANCE",
                        seance.getId(),
                        seance.getExercice().getNom() + " (" + seance.getRepetitionsTotales() + " reps)",
                        seance.getDateHeure()
                ));

        return Stream.concat(fluxRepas, fluxSeances)
                .sorted(Comparator.comparing(ActiviteRecenteResponse::dateHeure).reversed())
                .limit(5)
                .toList();
    }

    private double arrondir(double valeur) {
        return Math.round(valeur * 100.0) / 100.0;
    }
}
