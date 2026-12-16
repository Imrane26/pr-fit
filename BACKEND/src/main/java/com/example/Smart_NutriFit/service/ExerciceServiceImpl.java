package com.example.Smart_NutriFit.service;

import com.example.Smart_NutriFit.dto.request.ExerciceRequest;
import com.example.Smart_NutriFit.dto.response.ExerciceResponse;
import com.example.Smart_NutriFit.entity.Exercice;
import com.example.Smart_NutriFit.entity.TypeExercice;
import com.example.Smart_NutriFit.exception.ResourceNotFoundException;
import com.example.Smart_NutriFit.repository.ExerciceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ExerciceServiceImpl implements ExerciceService {

    private final ExerciceRepository exerciceRepository;

    @Override
    @Transactional
    public ExerciceResponse creerExercice(ExerciceRequest request) {
        String nomNettoye = request.nom().trim();
        if (exerciceRepository.existsByNomIgnoreCase(nomNettoye)) {
            throw new IllegalArgumentException("Un exercice avec le nom '" + nomNettoye + "' existe déjà.");
        }

        Exercice exercice = Exercice.builder()
                .nom(nomNettoye)
                .description(request.description())
                .seuilsAngulaires(request.seuilsAngulaires())
                .typeExercice(request.typeExercice())
                .build();

        return mapToResponse(exerciceRepository.save(exercice));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ExerciceResponse> listerExercices(TypeExercice typeExercice) {
        List<Exercice> exercices = (typeExercice != null)
                ? exerciceRepository.findByTypeExercice(typeExercice)
                : exerciceRepository.findAll();

        return exercices.stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public ExerciceResponse getExerciceById(Long id) {
        return mapToResponse(trouverExerciceOuLeverException(id));
    }

    @Override
    @Transactional
    public ExerciceResponse modifierExercice(Long id, ExerciceRequest request) {
        Exercice exercice = trouverExerciceOuLeverException(id);
        String nomNettoye = request.nom().trim();

        exerciceRepository.findByNomIgnoreCase(nomNettoye)
                .filter(existant -> !existant.getId().equals(id))
                .ifPresent(existant -> {
                    throw new IllegalArgumentException("Un autre exercice avec le nom '" + nomNettoye + "' existe déjà.");
                });

        exercice.setNom(nomNettoye);
        exercice.setDescription(request.description());
        exercice.setSeuilsAngulaires(request.seuilsAngulaires());
        exercice.setTypeExercice(request.typeExercice());

        return mapToResponse(exerciceRepository.save(exercice));
    }

    @Override
    @Transactional
    public void supprimerExercice(Long id) {
        Exercice exercice = trouverExerciceOuLeverException(id);
        exerciceRepository.delete(exercice);
    }

    private Exercice trouverExerciceOuLeverException(Long id) {
        return exerciceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Exercice non trouvé avec l'id : " + id));
    }

    private ExerciceResponse mapToResponse(Exercice exercice) {
        return new ExerciceResponse(
                exercice.getId(),
                exercice.getNom(),
                exercice.getDescription(),
                exercice.getSeuilsAngulaires(),
                exercice.getTypeExercice()
        );
    }
}
