package com.example.Smart_NutriFit.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "seances")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Seance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @ToString.Exclude
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "exercice_id", nullable = false)
    @ToString.Exclude
    private Exercice exercice;

    @NotNull(message = "La date et l'heure sont obligatoires")
    @Column(nullable = false)
    private LocalDateTime dateHeure;

    @NotNull(message = "La durée est obligatoire")
    @Min(value = 0, message = "La durée doit être positive ou nulle")
    @Builder.Default
    @Column(nullable = false)
    private Integer dureeSecondes = 0;

    @NotNull(message = "Le nombre total de répétitions est obligatoire")
    @Min(value = 0, message = "Les répétitions totales doivent être positives ou nulles")
    @Builder.Default
    @Column(nullable = false)
    private Integer repetitionsTotales = 0;

    @NotNull(message = "Le nombre de répétitions valides est obligatoire")
    @Min(value = 0, message = "Les répétitions valides doivent être positives ou nulles")
    @Builder.Default
    @Column(nullable = false)
    private Integer repetitionsValides = 0;

    @NotNull(message = "La source de la séance est obligatoire")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SourceSeance source;

    @OneToMany(mappedBy = "seance", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    @ToString.Exclude
    private List<ErreurPosture> erreursPosture = new ArrayList<>();

    public void ajouterErreur(ErreurPosture erreur) {
        this.erreursPosture.add(erreur);
        erreur.setSeance(this);
    }

    public void retirerErreur(ErreurPosture erreur) {
        this.erreursPosture.remove(erreur);
        erreur.setSeance(null);
    }

    public void viderErreurs() {
        this.erreursPosture.forEach(erreur -> erreur.setSeance(null));
        this.erreursPosture.clear();
    }
}
