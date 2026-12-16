package com.example.Smart_NutriFit.service;

import com.example.Smart_NutriFit.dto.request.GymRequest;
import com.example.Smart_NutriFit.dto.response.GymResponse;
import com.example.Smart_NutriFit.entity.Equipement;
import com.example.Smart_NutriFit.entity.Gym;
import com.example.Smart_NutriFit.exception.ResourceNotFoundException;
import com.example.Smart_NutriFit.repository.AvisRepository;
import com.example.Smart_NutriFit.repository.EquipementRepository;
import com.example.Smart_NutriFit.repository.GymRepository;
import com.example.Smart_NutriFit.repository.GymSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GymServiceImpl implements GymService {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("prixMensuel", "noteMoyenne");

    private final GymRepository gymRepository;
    private final EquipementRepository equipementRepository;
    private final AvisRepository avisRepository;

    @Override
    @Transactional(readOnly = true)
    public List<GymResponse> rechercherSalles(
            String ville,
            BigDecimal prixMax,
            String equipement,
            String sortBy,
            String direction
    ) {
        Specification<Gym> spec = GymSpecification.filterBy(ville, prixMax, equipement);
        Sort sort = buildSort(sortBy, direction);

        return gymRepository.findAll(spec, sort).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    private Sort buildSort(String sortBy, String direction) {
        if (sortBy == null || sortBy.trim().isEmpty()) {
            return Sort.unsorted();
        }

        String field = sortBy.trim();
        if (!ALLOWED_SORT_FIELDS.contains(field)) {
            throw new IllegalArgumentException(
                    "Champ de tri invalide : '" + field + "'. Valeurs autorisées : prixMensuel, noteMoyenne"
            );
        }

        Sort.Direction sortDirection = "desc".equalsIgnoreCase(direction != null ? direction.trim() : "")
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;

        return Sort.by(sortDirection, field);
    }

    @Override
    @Transactional
    public GymResponse creerSalle(GymRequest request) {
        Set<Equipement> equipements = resolveEquipements(request.getEquipements());

        Gym gym = Gym.builder()
                .nom(request.getNom())
                .adresse(request.getAdresse())
                .ville(request.getVille())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .prixMensuel(request.getPrixMensuel())
                .noteMoyenne(request.getNoteMoyenne() != null ? request.getNoteMoyenne() : 0.0)
                .equipements(equipements)
                .build();

        Gym savedGym = gymRepository.save(gym);
        return mapToResponse(savedGym);
    }

    @Override
    @Transactional
    public GymResponse modifierSalle(Long id, GymRequest request) {
        Gym gym = findGymById(id);

        gym.setNom(request.getNom());
        gym.setAdresse(request.getAdresse());
        gym.setVille(request.getVille());
        gym.setLatitude(request.getLatitude());
        gym.setLongitude(request.getLongitude());
        gym.setPrixMensuel(request.getPrixMensuel());
        if (request.getNoteMoyenne() != null) {
            gym.setNoteMoyenne(request.getNoteMoyenne());
        }
        if (request.getEquipements() != null) {
            gym.setEquipements(resolveEquipements(request.getEquipements()));
        }

        Gym updatedGym = gymRepository.save(gym);
        return mapToResponse(updatedGym);
    }

    @Override
    @Transactional(readOnly = true)
    public GymResponse getSalleById(Long id) {
        Gym gym = findGymById(id);
        return mapToResponse(gym);
    }

    private Gym findGymById(Long id) {
        return gymRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Salle de sport non trouvée avec l'identifiant : " + id));
    }

    private Set<Equipement> resolveEquipements(Set<String> equipementsNames) {
        Set<Equipement> equipements = new HashSet<>();
        if (equipementsNames != null && !equipementsNames.isEmpty()) {
            for (String nomEquipement : equipementsNames) {
                if (nomEquipement != null && !nomEquipement.trim().isEmpty()) {
                    String nomTrim = nomEquipement.trim();
                    Equipement equipement = equipementRepository.findByNomIgnoreCase(nomTrim)
                            .orElseGet(() -> equipementRepository.save(
                                    Equipement.builder()
                                            .nom(nomTrim)
                                            .build()
                            ));
                    equipements.add(equipement);
                }
            }
        }
        return equipements;
    }

    @Override
    @Transactional
    public void supprimerSalle(Long id) {
        if (!gymRepository.existsById(id)) {
            throw new ResourceNotFoundException("Impossible de supprimer : salle non trouvée avec l'id : " + id);
        }
        // Les avis référencent la salle : ils sont supprimés avec elle
        avisRepository.deleteByGymId(id);
        gymRepository.deleteById(id);
    }

    private GymResponse mapToResponse(Gym gym) {
        Set<String> equipementsNames = gym.getEquipements() != null
                ? gym.getEquipements().stream().map(Equipement::getNom).collect(Collectors.toSet())
                : Set.of();

        return GymResponse.builder()
                .id(gym.getId())
                .nom(gym.getNom())
                .adresse(gym.getAdresse())
                .ville(gym.getVille())
                .latitude(gym.getLatitude())
                .longitude(gym.getLongitude())
                .prixMensuel(gym.getPrixMensuel())
                .noteMoyenne(gym.getNoteMoyenne())
                .equipements(equipementsNames)
                .build();
    }
}

