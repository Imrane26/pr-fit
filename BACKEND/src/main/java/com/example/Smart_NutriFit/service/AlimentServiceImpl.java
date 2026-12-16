package com.example.Smart_NutriFit.service;

import com.example.Smart_NutriFit.dto.request.AlimentRequest;
import com.example.Smart_NutriFit.dto.response.AlimentResponse;
import com.example.Smart_NutriFit.entity.Aliment;
import com.example.Smart_NutriFit.exception.ResourceNotFoundException;
import com.example.Smart_NutriFit.repository.AlimentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AlimentServiceImpl implements AlimentService {

    private final AlimentRepository alimentRepository;

    @Override
    @Transactional
    public AlimentResponse creerAliment(AlimentRequest request) {
        String nomNettoye = request.nom().trim();
        if (alimentRepository.existsByNomIgnoreCase(nomNettoye)) {
            throw new IllegalArgumentException("Un aliment avec le nom '" + nomNettoye + "' existe déjà.");
        }

        Aliment aliment = Aliment.builder()
                .nom(nomNettoye)
                .caloriesPour100g(request.caloriesPour100g())
                .proteinesPour100g(request.proteinesPour100g())
                .glucidesPour100g(request.glucidesPour100g())
                .lipidesPour100g(request.lipidesPour100g())
                .source(request.source())
                .build();

        return mapToResponse(alimentRepository.save(aliment));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AlimentResponse> listerAliments(String recherche) {
        List<Aliment> aliments = (recherche != null && !recherche.trim().isEmpty())
                ? alimentRepository.findByNomContainingIgnoreCase(recherche.trim())
                : alimentRepository.findAll();

        return aliments.stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public AlimentResponse getAlimentById(Long id) {
        Aliment aliment = trouverAlimentOuLeverException(id);
        return mapToResponse(aliment);
    }

    @Override
    @Transactional
    public AlimentResponse modifierAliment(Long id, AlimentRequest request) {
        Aliment aliment = trouverAlimentOuLeverException(id);
        String nomNettoye = request.nom().trim();

        alimentRepository.findByNomIgnoreCase(nomNettoye)
                .filter(existant -> !existant.getId().equals(id))
                .ifPresent(existant -> {
                    throw new IllegalArgumentException("Un autre aliment avec le nom '" + nomNettoye + "' existe déjà.");
                });

        aliment.setNom(nomNettoye);
        aliment.setCaloriesPour100g(request.caloriesPour100g());
        aliment.setProteinesPour100g(request.proteinesPour100g());
        aliment.setGlucidesPour100g(request.glucidesPour100g());
        aliment.setLipidesPour100g(request.lipidesPour100g());
        aliment.setSource(request.source());

        return mapToResponse(alimentRepository.save(aliment));
    }

    @Override
    @Transactional
    public void supprimerAliment(Long id) {
        Aliment aliment = trouverAlimentOuLeverException(id);
        alimentRepository.delete(aliment);
    }

    private Aliment trouverAlimentOuLeverException(Long id) {
        return alimentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Aliment non trouvé avec l'id : " + id));
    }

    private AlimentResponse mapToResponse(Aliment aliment) {
        return new AlimentResponse(
                aliment.getId(),
                aliment.getNom(),
                aliment.getCaloriesPour100g(),
                aliment.getProteinesPour100g(),
                aliment.getGlucidesPour100g(),
                aliment.getLipidesPour100g(),
                aliment.getSource()
        );
    }
}
