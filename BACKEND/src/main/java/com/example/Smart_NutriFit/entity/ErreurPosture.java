package com.example.Smart_NutriFit.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

@Entity
@Table(name = "erreurs_posture")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class ErreurPosture {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "seance_id", nullable = false)
    @ToString.Exclude
    private Seance seance;

    @NotBlank(message = "Le type d'erreur de posture est obligatoire")
    @Column(nullable = false)
    private String typeErreur;

    @NotNull(message = "La fréquence est obligatoire")
    @Min(value = 1, message = "La fréquence doit être supérieure ou égale à 1")
    @Column(nullable = false)
    private Integer frequence;
}
