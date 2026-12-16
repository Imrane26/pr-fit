package com.example.Smart_NutriFit.service;

import com.example.Smart_NutriFit.dto.request.AvisRequest;
import com.example.Smart_NutriFit.dto.response.AvisResponse;
import com.example.Smart_NutriFit.entity.Avis;
import com.example.Smart_NutriFit.entity.Gym;
import com.example.Smart_NutriFit.entity.Role;
import com.example.Smart_NutriFit.entity.User;
import com.example.Smart_NutriFit.exception.ResourceNotFoundException;
import com.example.Smart_NutriFit.repository.AvisRepository;
import com.example.Smart_NutriFit.repository.GymRepository;
import com.example.Smart_NutriFit.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AvisServiceImpl implements AvisService {

    private final AvisRepository avisRepository;
    private final GymRepository gymRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public AvisResponse posterAvis(Long gymId, String email, AvisRequest request) {
        User user = trouverUtilisateurParEmail(email);
        Gym gym = trouverGymOuLeverException(gymId);

        if (avisRepository.existsByUserIdAndGymId(user.getId(), gymId)) {
            throw new IllegalArgumentException("Vous avez déjà publié un avis pour cette salle de sport.");
        }

        Avis avis = Avis.builder()
                .user(user)
                .gym(gym)
                .note(request.note())
                .commentaire(request.commentaire() != null ? request.commentaire().trim() : null)
                .build();

        Avis saved = avisRepository.save(avis);
        recalculerNoteMoyenne(gym);
        return mapToResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AvisResponse> listerAvisParGym(Long gymId) {
        if (!gymRepository.existsById(gymId)) {
            throw new ResourceNotFoundException("Salle de sport non trouvée avec l'id : " + gymId);
        }

        return avisRepository.findByGymIdOrderByDateCreationDesc(gymId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional
    public void supprimerAvis(Long gymId, Long avisId, String email) {
        User user = trouverUtilisateurParEmail(email);
        Avis avis = avisRepository.findById(avisId)
                .orElseThrow(() -> new ResourceNotFoundException("Avis non trouvé avec l'id : " + avisId));

        if (!avis.getGym().getId().equals(gymId)) {
            throw new ResourceNotFoundException("Avis non trouvé pour cette salle de sport.");
        }

        boolean estAuteur = avis.getUser().getId().equals(user.getId());
        boolean estAdmin = user.getRole() == Role.ROLE_ADMIN;

        if (!estAuteur && !estAdmin) {
            throw new AccessDeniedException("Vous n'êtes pas autorisé à supprimer cet avis.");
        }

        Gym gym = avis.getGym();
        avisRepository.delete(avis);
        avisRepository.flush();
        recalculerNoteMoyenne(gym);
    }

    private void recalculerNoteMoyenne(Gym gym) {
        Double moyenne = avisRepository.calculerMoyennePourGym(gym.getId());
        double moyenneArrondie = Math.round((moyenne != null ? moyenne : 0.0) * 100.0) / 100.0;
        gym.setNoteMoyenne(moyenneArrondie);
        gymRepository.save(gym);
    }

    private Gym trouverGymOuLeverException(Long gymId) {
        return gymRepository.findById(gymId)
                .orElseThrow(() -> new ResourceNotFoundException("Salle de sport non trouvée avec l'id : " + gymId));
    }

    private User trouverUtilisateurParEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé avec l'email : " + email));
    }

    private AvisResponse mapToResponse(Avis avis) {
        return new AvisResponse(
                avis.getId(),
                avis.getGym().getId(),
                avis.getUser().getFirstName(),
                avis.getUser().getLastName(),
                avis.getNote(),
                avis.getCommentaire(),
                avis.getDateCreation()
        );
    }
}
