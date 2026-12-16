package com.example.Smart_NutriFit.service;

import com.example.Smart_NutriFit.dto.request.AlimentDetecteRequest;
import com.example.Smart_NutriFit.dto.request.CreerRepasRequest;
import com.example.Smart_NutriFit.dto.request.DetectionIARequest;
import com.example.Smart_NutriFit.dto.request.LigneRepasRequest;
import com.example.Smart_NutriFit.dto.response.RepasResponse;
import com.example.Smart_NutriFit.entity.*;
import com.example.Smart_NutriFit.exception.ResourceNotFoundException;
import com.example.Smart_NutriFit.repository.AlimentRepository;
import com.example.Smart_NutriFit.repository.RepasRepository;
import com.example.Smart_NutriFit.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RepasServiceImplTest {

    @Mock
    private RepasRepository repasRepository;

    @Mock
    private AlimentRepository alimentRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private RepasServiceImpl repasService;

    private User user;
    private Aliment poulet;
    private Aliment riz;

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

        poulet = Aliment.builder()
                .id(10L)
                .nom("Poulet grillé")
                .caloriesPour100g(165.0)
                .proteinesPour100g(31.0)
                .glucidesPour100g(0.0)
                .lipidesPour100g(3.6)
                .source(SourceAliment.CIQUAL)
                .build();

        riz = Aliment.builder()
                .id(11L)
                .nom("Riz basmati")
                .caloriesPour100g(130.33)
                .proteinesPour100g(2.7)
                .glucidesPour100g(28.2)
                .lipidesPour100g(0.3)
                .source(SourceAliment.CIQUAL)
                .build();
    }

    @Test
    void creerRepasManuel_calculeEtArronditLesTotaux() {
        CreerRepasRequest request = new CreerRepasRequest(
                LocalDateTime.of(2026, 12, 13, 12, 30),
                TypeRepas.DEJEUNER,
                List.of(
                        new LigneRepasRequest(10L, 150.0),
                        new LigneRepasRequest(11L, 125.0)
                )
        );

        when(userRepository.findByEmail("youssef@test.com")).thenReturn(Optional.of(user));
        when(alimentRepository.findById(10L)).thenReturn(Optional.of(poulet));
        when(alimentRepository.findById(11L)).thenReturn(Optional.of(riz));
        when(repasRepository.save(any(Repas.class))).thenAnswer(inv -> {
            Repas r = inv.getArgument(0);
            r.setId(100L);
            return r;
        });

        RepasResponse response = repasService.creerRepasManuel("youssef@test.com", request);

        assertNotNull(response);
        assertEquals(SourceRepas.MANUEL, response.source());
        assertEquals(2, response.lignes().size());
        // Poulet (150g): 247.5 kcal, 46.5 P, 0 G, 5.4 L
        // Riz (125g): 162.9125 kcal, 3.375 P, 35.25 G, 0.375 L
        assertEquals(410.41, response.totalCalories());
        assertEquals(49.88, response.totalProteines());
        assertEquals(35.25, response.totalGlucides());
        assertEquals(5.78, response.totalLipides());
        verify(repasRepository).save(any(Repas.class));
    }

    @Test
    void creerRepasDepuisIA_avecAlimentConnuEtInconnu_creeAlimentEstimeFallback() {
        DetectionIARequest request = new DetectionIARequest(
                LocalDateTime.of(2026, 12, 13, 20, 0),
                TypeRepas.DINER,
                List.of(
                        new AlimentDetecteRequest("Poulet grillé", 200.0, 0.95),
                        new AlimentDetecteRequest("Sauce Secrète", 30.0, 0.72)
                )
        );

        when(userRepository.findByEmail("youssef@test.com")).thenReturn(Optional.of(user));
        when(alimentRepository.findByNomIgnoreCase("Poulet grillé")).thenReturn(Optional.of(poulet));
        when(alimentRepository.findByNomIgnoreCase("Sauce Secrète")).thenReturn(Optional.empty());
        when(alimentRepository.save(any(Aliment.class))).thenAnswer(inv -> {
            Aliment a = inv.getArgument(0);
            a.setId(99L);
            return a;
        });
        when(repasRepository.save(any(Repas.class))).thenAnswer(inv -> {
            Repas r = inv.getArgument(0);
            r.setId(101L);
            return r;
        });

        RepasResponse response = repasService.creerRepasDepuisIA("youssef@test.com", request);

        ArgumentCaptor<Aliment> alimentCaptor = ArgumentCaptor.forClass(Aliment.class);
        verify(alimentRepository).save(alimentCaptor.capture());
        Aliment alimentCree = alimentCaptor.getValue();

        assertEquals("Sauce Secrète", alimentCree.getNom());
        assertEquals(SourceAliment.IA_ESTIME, alimentCree.getSource());
        assertEquals(0.0, alimentCree.getCaloriesPour100g());
        assertEquals(0.0, alimentCree.getProteinesPour100g());
        assertEquals(0.0, alimentCree.getGlucidesPour100g());
        assertEquals(0.0, alimentCree.getLipidesPour100g());

        assertEquals(SourceRepas.IA, response.source());
        assertEquals(330.0, response.totalCalories());
        assertEquals(0.72, response.lignes().get(1).indiceConfianceIA());
    }

    @Test
    void supprimerRepas_utilisateurNonProprietaire_leveResourceNotFoundException() {
        when(userRepository.findByEmail("youssef@test.com")).thenReturn(Optional.of(user));
        when(repasRepository.findByIdAndUserId(999L, 1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class,
                () -> repasService.supprimerRepas("youssef@test.com", 999L));

        verify(repasRepository, never()).delete(any());
    }
}
