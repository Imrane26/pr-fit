package com.example.Smart_NutriFit.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Entity
@Table(name = "exercices")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Exercice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @NotBlank(message = "Le nom de l'exercice est obligatoire")
    @Column(nullable = false, unique = true)
    private String nom;

    @Column(length = 1000)
    private String description;

    @Column(columnDefinition = "TEXT")
    private String seuilsAngulaires;

    @NotNull(message = "Le type d'exercice est obligatoire")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeExercice typeExercice;
}
