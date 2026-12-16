package com.example.Smart_NutriFit.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "aliments")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Aliment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @Column(nullable = false, unique = true)
    private String nom;

    @Builder.Default
    @Column(nullable = false)
    private Double caloriesPour100g = 0.0;

    @Builder.Default
    @Column(nullable = false)
    private Double proteinesPour100g = 0.0;

    @Builder.Default
    @Column(nullable = false)
    private Double glucidesPour100g = 0.0;

    @Builder.Default
    @Column(nullable = false)
    private Double lipidesPour100g = 0.0;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SourceAliment source;
}
