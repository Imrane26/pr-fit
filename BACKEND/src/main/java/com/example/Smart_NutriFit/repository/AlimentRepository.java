package com.example.Smart_NutriFit.repository;

import com.example.Smart_NutriFit.entity.Aliment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AlimentRepository extends JpaRepository<Aliment, Long> {

    Optional<Aliment> findByNomIgnoreCase(String nom);

    List<Aliment> findByNomContainingIgnoreCase(String recherche);

    boolean existsByNomIgnoreCase(String nom);
}
