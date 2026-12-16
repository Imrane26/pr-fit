package com.example.Smart_NutriFit.service;

import com.example.Smart_NutriFit.dto.request.AlimentDetecteRequest;
import com.example.Smart_NutriFit.dto.request.CreerRepasRequest;
import com.example.Smart_NutriFit.dto.request.DetectionIARequest;
import com.example.Smart_NutriFit.dto.request.LigneRepasRequest;
import com.example.Smart_NutriFit.dto.response.LigneRepasResponse;
import com.example.Smart_NutriFit.dto.response.RepasResponse;
import com.example.Smart_NutriFit.entity.*;
import com.example.Smart_NutriFit.exception.ResourceNotFoundException;
import com.example.Smart_NutriFit.repository.AlimentRepository;
import com.example.Smart_NutriFit.repository.RepasRepository;
import com.example.Smart_NutriFit.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RepasServiceImpl implements RepasService {

    private final RepasRepository repasRepository;
    private final AlimentRepository alimentRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public RepasResponse creerRepasManuel(String email, CreerRepasRequest request) {
        User user = trouverUtilisateurParEmail(email);

        Repas repas = Repas.builder()
                .user(user)
                .dateHeure(request.dateHeure() != null ? request.dateHeure() : LocalDateTime.now())
                .typeRepas(request.typeRepas())
                .source(SourceRepas.MANUEL)
                .build();

        for (LigneRepasRequest ligneReq : request.lignes()) {
            Aliment aliment = alimentRepository.findById(ligneReq.alimentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Aliment non trouvé avec l'id : " + ligneReq.alimentId()));

            LigneRepas ligne = LigneRepas.builder()
                    .aliment(aliment)
                    .portionGrammes(ligneReq.portionGrammes())
                    .indiceConfianceIA(null)
                    .build();

            repas.ajouterLigne(ligne);
        }

        calculerTotaux(repas);
        return mapToResponse(repasRepository.save(repas));
    }

    @Override
    @Transactional
    public RepasResponse creerRepasDepuisIA(String email, DetectionIARequest request) {
        User user = trouverUtilisateurParEmail(email);

        Repas repas = Repas.builder()
                .user(user)
                .dateHeure(request.dateHeure() != null ? request.dateHeure() : LocalDateTime.now())
                .typeRepas(request.typeRepas())
                .source(request.source() != null ? request.source() : SourceRepas.IA)
                .build();

        for (AlimentDetecteRequest detecte : request.alimentsDetectes()) {
            String nomNettoye = detecte.nomAliment().trim();
            Aliment aliment = alimentRepository.findByNomIgnoreCase(nomNettoye)
                    .map(existant -> completerValeursSiEstime(existant, detecte))
                    .orElseGet(() -> creerAlimentDetecte(nomNettoye, detecte));

            LigneRepas ligne = LigneRepas.builder()
                    .aliment(aliment)
                    .portionGrammes(detecte.portionGrammes())
                    .indiceConfianceIA(detecte.indiceConfianceIA())
                    .build();

            repas.ajouterLigne(ligne);
        }

        calculerTotaux(repas);
        return mapToResponse(repasRepository.save(repas));
    }

    @Override
    @Transactional(readOnly = true)
    public List<RepasResponse> getHistoriqueRepas(String email) {
        User user = trouverUtilisateurParEmail(email);
        return repasRepository.findByUserIdOrderByDateHeureDesc(user.getId())
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public RepasResponse getRepasById(String email, Long repasId) {
        User user = trouverUtilisateurParEmail(email);
        Repas repas = repasRepository.findByIdAndUserId(repasId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Repas non trouvé avec l'id : " + repasId));
        return mapToResponse(repas);
    }

    @Override
    @Transactional
    public void supprimerRepas(String email, Long repasId) {
        User user = trouverUtilisateurParEmail(email);
        Repas repas = repasRepository.findByIdAndUserId(repasId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Repas non trouvé avec l'id : " + repasId));
        repasRepository.delete(repas);
    }

    private void calculerTotaux(Repas repas) {
        double totalCalories = 0.0;
        double totalProteines = 0.0;
        double totalGlucides = 0.0;
        double totalLipides = 0.0;

        for (LigneRepas ligne : repas.getLignes()) {
            Aliment aliment = ligne.getAliment();
            double portion = ligne.getPortionGrammes();

            totalCalories += calculerMacroPourPortion(aliment.getCaloriesPour100g(), portion);
            totalProteines += calculerMacroPourPortion(aliment.getProteinesPour100g(), portion);
            totalGlucides += calculerMacroPourPortion(aliment.getGlucidesPour100g(), portion);
            totalLipides += calculerMacroPourPortion(aliment.getLipidesPour100g(), portion);
        }

        repas.setTotalCalories(arrondir(totalCalories));
        repas.setTotalProteines(arrondir(totalProteines));
        repas.setTotalGlucides(arrondir(totalGlucides));
        repas.setTotalLipides(arrondir(totalLipides));
    }

    private double calculerMacroPourPortion(Double valeurPour100g, Double portionGrammes) {
        return (valeurPour100g * portionGrammes) / 100.0;
    }

    private double arrondir(double valeur) {
        return Math.round(valeur * 100.0) / 100.0;
    }

    /**
     * Crée un aliment inconnu. Si l'analyse fournit les valeurs pour 100 g (table Ciqual),
     * elles sont utilisées ; sinon l'aliment est créé à 0 avec la source IA_ESTIME.
     */
    private Aliment creerAlimentDetecte(String nom, AlimentDetecteRequest detecte) {
        boolean valeurs = detecte.aValeursNutritionnelles();
        Aliment nouvelAliment = Aliment.builder()
                .nom(nom)
                .caloriesPour100g(valeurs ? detecte.caloriesPour100g() : 0.0)
                .proteinesPour100g(valeurs ? detecte.proteinesPour100g() : 0.0)
                .glucidesPour100g(valeurs ? detecte.glucidesPour100g() : 0.0)
                .lipidesPour100g(valeurs ? detecte.lipidesPour100g() : 0.0)
                .source(valeurs ? SourceAliment.CIQUAL : SourceAliment.IA_ESTIME)
                .build();
        return alimentRepository.save(nouvelAliment);
    }

    /** Un aliment créé à 0 (IA_ESTIME) reçoit ses vraies valeurs dès qu'une analyse les fournit. */
    private Aliment completerValeursSiEstime(Aliment aliment, AlimentDetecteRequest detecte) {
        if (aliment.getSource() == SourceAliment.IA_ESTIME && detecte.aValeursNutritionnelles()) {
            aliment.setCaloriesPour100g(detecte.caloriesPour100g());
            aliment.setProteinesPour100g(detecte.proteinesPour100g());
            aliment.setGlucidesPour100g(detecte.glucidesPour100g());
            aliment.setLipidesPour100g(detecte.lipidesPour100g());
            aliment.setSource(SourceAliment.CIQUAL);
            return alimentRepository.save(aliment);
        }
        return aliment;
    }

    private User trouverUtilisateurParEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur non trouvé avec l'email : " + email));
    }

    private RepasResponse mapToResponse(Repas repas) {
        List<LigneRepasResponse> lignesResponse = repas.getLignes()
                .stream()
                .map(this::mapLigneToResponse)
                .toList();

        return new RepasResponse(
                repas.getId(),
                repas.getDateHeure(),
                repas.getTypeRepas(),
                repas.getSource(),
                repas.getTotalCalories(),
                repas.getTotalProteines(),
                repas.getTotalGlucides(),
                repas.getTotalLipides(),
                lignesResponse
        );
    }

    private LigneRepasResponse mapLigneToResponse(LigneRepas ligne) {
        Aliment aliment = ligne.getAliment();
        double portion = ligne.getPortionGrammes();

        return new LigneRepasResponse(
                ligne.getId(),
                aliment.getId(),
                aliment.getNom(),
                portion,
                ligne.getIndiceConfianceIA(),
                arrondir(calculerMacroPourPortion(aliment.getCaloriesPour100g(), portion)),
                arrondir(calculerMacroPourPortion(aliment.getProteinesPour100g(), portion)),
                arrondir(calculerMacroPourPortion(aliment.getGlucidesPour100g(), portion)),
                arrondir(calculerMacroPourPortion(aliment.getLipidesPour100g(), portion))
        );
    }
}
