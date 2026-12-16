package com.example.Smart_NutriFit.repository;

import com.example.Smart_NutriFit.entity.Exercice;
import com.example.Smart_NutriFit.entity.TypeExercice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ExerciceRepository extends JpaRepository<Exercice, Long> {

    Optional<Exercice> findByNomIgnoreCase(String nom);

    boolean existsByNomIgnoreCase(String nom);

    List<Exercice> findByTypeExercice(TypeExercice typeExercice);
}
