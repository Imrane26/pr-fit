package com.example.Smart_NutriFit.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "repas")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Repas {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @ToString.Exclude
    private User user;

    @Column(nullable = false)
    private LocalDateTime dateHeure;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeRepas typeRepas;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SourceRepas source;

    @Builder.Default
    @Column(nullable = false)
    private Double totalCalories = 0.0;

    @Builder.Default
    @Column(nullable = false)
    private Double totalProteines = 0.0;

    @Builder.Default
    @Column(nullable = false)
    private Double totalGlucides = 0.0;

    @Builder.Default
    @Column(nullable = false)
    private Double totalLipides = 0.0;

    @OneToMany(mappedBy = "repas", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    @ToString.Exclude
    private List<LigneRepas> lignes = new ArrayList<>();

    public void ajouterLigne(LigneRepas ligne) {
        this.lignes.add(ligne);
        ligne.setRepas(this);
    }

    public void retirerLigne(LigneRepas ligne) {
        this.lignes.remove(ligne);
        ligne.setRepas(null);
    }

    public void viderLignes() {
        this.lignes.forEach(ligne -> ligne.setRepas(null));
        this.lignes.clear();
    }
}
