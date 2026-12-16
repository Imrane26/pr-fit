package com.example.Smart_NutriFit.service;

import com.example.Smart_NutriFit.dto.request.AvisRequest;
import com.example.Smart_NutriFit.dto.response.AvisResponse;
import com.example.Smart_NutriFit.entity.Avis;
import com.example.Smart_NutriFit.entity.Gym;
import com.example.Smart_NutriFit.entity.Role;
import com.example.Smart_NutriFit.entity.User;
import com.example.Smart_NutriFit.repository.AvisRepository;
import com.example.Smart_NutriFit.repository.GymRepository;
import com.example.Smart_NutriFit.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AvisServiceImplTest {

    @Mock
    private AvisRepository avisRepository;

    @Mock
    private GymRepository gymRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private AvisServiceImpl avisService;

    private User auteur;
    private User autreUser;
    private Gym gym;

    @BeforeEach
    void setUp() {
        auteur = User.builder()
                .id(1L)
                .firstName("Youssef")
                .lastName("Auteur")
                .email("auteur@test.com")
                .password("encoded")
                .role(Role.ROLE_USER)
                .build();

        autreUser = User.builder()
                .id(2L)
                .firstName("Autre")
                .lastName("User")
                .email("autre@test.com")
                .password("encoded")
                .role(Role.ROLE_USER)
                .build();

        gym = Gym.builder()
                .id(10L)
                .nom("FitClub")
                .adresse("12 Rue de Paris")
                .ville("Paris")
                .prixMensuel(new BigDecimal("39.90"))
                .noteMoyenne(0.0)
                .build();
    }

    @Test
    void posterAvis_dejaNoteParUtilisateur_leveIllegalArgumentException() {
        AvisRequest request = new AvisRequest(5, "Super salle !");

        when(userRepository.findByEmail("auteur@test.com")).thenReturn(Optional.of(auteur));
        when(gymRepository.findById(10L)).thenReturn(Optional.of(gym));
        when(avisRepository.existsByUserIdAndGymId(1L, 10L)).thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> avisService.posterAvis(10L, "auteur@test.com", request));

        verify(avisRepository, never()).save(any());
    }

    @Test
    void posterAvis_recalculeEtArronditNoteMoyenneDeLaSalle() {
        AvisRequest request = new AvisRequest(5, "Très propre et bien équipée");

        when(userRepository.findByEmail("auteur@test.com")).thenReturn(Optional.of(auteur));
        when(gymRepository.findById(10L)).thenReturn(Optional.of(gym));
        when(avisRepository.existsByUserIdAndGymId(1L, 10L)).thenReturn(false);
        when(avisRepository.save(any(Avis.class))).thenAnswer(inv -> {
            Avis a = inv.getArgument(0);
            a.setId(50L);
            return a;
        });
        when(avisRepository.calculerMoyennePourGym(10L)).thenReturn(4.3333333);

        AvisResponse response = avisService.posterAvis(10L, "auteur@test.com", request);

        assertNotNull(response);
        assertEquals(50L, response.id());
        assertEquals(4.33, gym.getNoteMoyenne());
        verify(gymRepository).save(gym);
    }

    @Test
    void supprimerAvis_utilisateurNiAuteurNiAdmin_leveAccessDeniedException() {
        Avis avis = Avis.builder()
                .id(50L)
                .user(auteur)
                .gym(gym)
                .note(4)
                .commentaire("Bien")
                .build();

        when(userRepository.findByEmail("autre@test.com")).thenReturn(Optional.of(autreUser));
        when(avisRepository.findById(50L)).thenReturn(Optional.of(avis));

        assertThrows(AccessDeniedException.class,
                () -> avisService.supprimerAvis(10L, 50L, "autre@test.com"));

        verify(avisRepository, never()).delete(any());
    }
}
