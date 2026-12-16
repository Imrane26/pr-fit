package com.example.Smart_NutriFit.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "lignes_repas")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class LigneRepas {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "repas_id", nullable = false)
    @ToString.Exclude
    private Repas repas;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "aliment_id", nullable = false)
    @ToString.Exclude
    private Aliment aliment;

    @Column(nullable = false)
    private Double portionGrammes;

    private Double indiceConfianceIA;
}
