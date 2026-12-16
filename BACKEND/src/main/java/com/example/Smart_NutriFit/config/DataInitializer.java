package com.example.Smart_NutriFit.config;

import com.example.Smart_NutriFit.entity.Equipement;
import com.example.Smart_NutriFit.entity.Exercice;
import com.example.Smart_NutriFit.entity.Gym;
import com.example.Smart_NutriFit.entity.Objectif;
import com.example.Smart_NutriFit.entity.Role;
import com.example.Smart_NutriFit.entity.TypeExercice;
import com.example.Smart_NutriFit.entity.User;
import com.example.Smart_NutriFit.repository.EquipementRepository;
import com.example.Smart_NutriFit.repository.ExerciceRepository;
import com.example.Smart_NutriFit.repository.GymRepository;
import com.example.Smart_NutriFit.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Données de départ, créées au premier lancement seulement (chaque élément n'est ajouté que s'il manque) :
 * - les exercices reconnus par le coach virtuel FitMotion (nécessaires pour enregistrer une séance) ;
 * - quelques salles de sport (sans note : les notes viennent des avis des utilisateurs) ;
 * - deux comptes de démonstration (athlète et administrateur).
 * Désactivable avec la variable d'environnement SEED_DATA=false.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ExerciceRepository exerciceRepository;
    private final GymRepository gymRepository;
    private final EquipementRepository equipementRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.seed-data:true}")
    private boolean seedData;

    private record ExerciceInit(String nom, String description) {}

    private record GymInit(String nom, String adresse, String ville, double lat, double lng, int prix, List<String> equipements) {}

    /** Mêmes noms que ceux affichés par le coach virtuel (FitMotion). */
    private static final List<ExerciceInit> EXERCICES = List.of(
            new ExerciceInit("Squat", "Flexion des jambes, dos droit, cuisses jusqu'à l'horizontale."),
            new ExerciceInit("Pompes", "Corps gainé, poitrine jusqu'au sol, extension complète des bras."),
            new ExerciceInit("Curl biceps", "Flexion des coudes, coudes fixes le long du corps."),
            new ExerciceInit("Développé épaules", "Poussée verticale des haltères au-dessus de la tête."),
            new ExerciceInit("Soulevé de terre", "Charge soulevée du sol, dos neutre, poussée des hanches."),
            new ExerciceInit("Tractions", "Menton au-dessus de la barre, descente contrôlée."),
            new ExerciceInit("Développé couché", "Poussée horizontale allongé sur un banc.")
    );

    private static final List<GymInit> GYMS = List.of(
            new GymInit("Fitness Park République", "24 Place de la République", "Paris", 48.8675, 2.3638, 30,
                    List.of("Musculation", "Cardio", "Piscine", "Sauna", "CrossFit", "Hammam")),
            new GymInit("Neoness Bastille", "18 Boulevard Richard Lenoir", "Paris", 48.8556, 2.3708, 25,
                    List.of("Cardio", "Musculation", "Cours collectifs", "Climatisation")),
            new GymInit("Atlas Fitness Club", "142 Boulevard Zerktouni", "Casablanca", 33.5898, -7.6322, 35,
                    List.of("Musculation", "Cardio", "Piscine", "Cours collectifs", "Sauna"))
    );

    @Override
    @Transactional
    public void run(String... args) {
        if (!seedData) {
            return;
        }
        creerComptesDemo();
        creerExercices();
        creerSalles();
    }

    private void creerComptesDemo() {
        creerCompte("user@smartnutrifit.fr", "password123", "Thomas", "Dupont", Role.ROLE_USER, 28, 178.0, 74.0, Objectif.PRISE_MASSE);
        creerCompte("admin@smartnutrifit.fr", "admin123", "Alexandre", "Martin", Role.ROLE_ADMIN, 32, 182.0, 80.0, Objectif.MAINTIEN);
    }

    private void creerCompte(String email, String motDePasse, String prenom, String nom, Role role,
                             int age, double taille, double poids, Objectif objectif) {
        if (userRepository.existsByEmail(email)) {
            return;
        }
        userRepository.save(User.builder()
                .email(email)
                .password(passwordEncoder.encode(motDePasse))
                .firstName(prenom)
                .lastName(nom)
                .role(role)
                .age(age)
                .taille(taille)
                .poids(poids)
                .objectif(objectif)
                .build());
        log.info("Compte de démonstration créé : {}", email);
    }

    private void creerExercices() {
        for (ExerciceInit e : EXERCICES) {
            if (!exerciceRepository.existsByNomIgnoreCase(e.nom())) {
                exerciceRepository.save(Exercice.builder()
                        .nom(e.nom())
                        .description(e.description())
                        .typeExercice(TypeExercice.FORCE)
                        .build());
            }
        }
    }

    private void creerSalles() {
        if (gymRepository.count() > 0) {
            return;
        }
        for (GymInit g : GYMS) {
            Set<Equipement> equipements = new HashSet<>();
            for (String nom : g.equipements()) {
                equipements.add(equipementRepository.findByNomIgnoreCase(nom)
                        .orElseGet(() -> equipementRepository.save(Equipement.builder().nom(nom).build())));
            }
            gymRepository.save(Gym.builder()
                    .nom(g.nom())
                    .adresse(g.adresse())
                    .ville(g.ville())
                    .latitude(g.lat())
                    .longitude(g.lng())
                    .prixMensuel(BigDecimal.valueOf(g.prix()))
                    .equipements(equipements)
                    .build());
        }
        log.info("{} salles de sport créées", GYMS.size());
    }
}
