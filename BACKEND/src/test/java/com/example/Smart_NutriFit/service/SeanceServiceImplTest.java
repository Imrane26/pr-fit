package com.example.Smart_NutriFit.service;

import com.example.Smart_NutriFit.dto.request.EnregistrerSeanceRequest;
import com.example.Smart_NutriFit.dto.response.ProgressionStatsResponse;
import com.example.Smart_NutriFit.entity.*;
import com.example.Smart_NutriFit.repository.ErreurPostureRepository;
import com.example.Smart_NutriFit.repository.ExerciceRepository;
import com.example.Smart_NutriFit.repository.SeanceRepository;
import com.example.Smart_NutriFit.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SeanceServiceImplTest {

    @Mock
    private SeanceRepository seanceRepository;

    @Mock
    private ExerciceRepository exerciceRepository;

    @Mock
    private ErreurPostureRepository erreurPostureRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private SeanceServiceImpl seanceService;

    private User user;
    private Exercice squat;

    @BeforeEach
    void setUp() {
        user = User.builder()
                .id(1L)
                .firstName("Youssef")
                .lastName("Test")
                .email("youssef@test.com")
                .password("encoded")
                .role(Role.ROLE_USER)
                .build();

        squat = Exercice.builder()
                .id(5L)
                .nom("Squat")
                .typeExercice(TypeExercice.FORCE)
                .build();
    }

    @Test
    void enregistrerSeance_repetitionsValidesSuperieuresAuxTotales_leveIllegalArgumentException() {
        EnregistrerSeanceRequest request = new EnregistrerSeanceRequest(
                5L,
                LocalDateTime.now(),
                120,
                10,
                15,
                SourceSeance.IA_CAMERA,
                List.of()
        );

        assertThrows(IllegalArgumentException.class,
                () -> seanceService.enregistrerSeance("youssef@test.com", request));

        verify(seanceRepository, never()).save(any());
    }

    @Test
    void getStatsProgression_calculeTauxMoyenPondereEtErreursFrequentes() {
        Seance s1 = Seance.builder()
                .id(1L)
                .user(user)
                .exercice(squat)
                .dateHeure(LocalDateTime.now().minusDays(1))
                .dureeSecondes(300)
                .repetitionsTotales(10)
                .repetitionsValides(10)
                .source(SourceSeance.IA_CAMERA)
                .build();

        Seance s2 = Seance.builder()
                .id(2L)
                .user(user)
                .exercice(squat)
                .dateHeure(LocalDateTime.now())
                .dureeSecondes(600)
                .repetitionsTotales(30)
                .repetitionsValides(10)
                .source(SourceSeance.IA_CAMERA)
                .build();

        when(userRepository.findByEmail("youssef@test.com")).thenReturn(Optional.of(user));
        when(seanceRepository.findByUserIdOrderByDateHeureDesc(1L)).thenReturn(List.of(s2, s1));
        when(erreurPostureRepository.findErreursFrequentesByUserId(1L))
                .thenReturn(Collections.singletonList(new Object[]{"DOS_ARRONDI", 4L}));

        ProgressionStatsResponse stats = seanceService.getStatsProgression("youssef@test.com");

        assertEquals(2, stats.totalSeances());
        assertEquals(900, stats.dureeTotaleSecondes());
        assertEquals(40, stats.totalRepetitions());
        assertEquals(20, stats.totalRepetitionsValides());
        // Taux pondéré : 20 / 40 * 100 = 50.0% (et non la moyenne des taux 100% et 33.33%)
        assertEquals(50.0, stats.tauxReussiteMoyenPourcent());
        assertEquals(1, stats.erreursFrequentes().size());
        assertEquals("DOS_ARRONDI", stats.erreursFrequentes().get(0).typeErreur());
        assertEquals(4L, stats.erreursFrequentes().get(0).totalOccurrences());
    }

    @Test
    void getStatsProgression_aucuneRepetition_protegeContreDivisionParZero() {
        when(userRepository.findByEmail("youssef@test.com")).thenReturn(Optional.of(user));
        when(seanceRepository.findByUserIdOrderByDateHeureDesc(1L)).thenReturn(List.of());
        when(erreurPostureRepository.findErreursFrequentesByUserId(1L)).thenReturn(List.of());

        ProgressionStatsResponse stats = seanceService.getStatsProgression("youssef@test.com");

        assertEquals(0, stats.totalSeances());
        assertEquals(0.0, stats.tauxReussiteMoyenPourcent());
        assertTrue(stats.erreursFrequentes().isEmpty());
    }
}
