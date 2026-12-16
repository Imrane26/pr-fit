package com.example.Smart_NutriFit.repository;

import com.example.Smart_NutriFit.entity.Repas;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface RepasRepository extends JpaRepository<Repas, Long> {

    List<Repas> findByUserIdOrderByDateHeureDesc(Long userId);

    List<Repas> findTop5ByUserIdOrderByDateHeureDesc(Long userId);

    List<Repas> findByUserIdAndDateHeureBetweenOrderByDateHeureAsc(Long userId, LocalDateTime debut, LocalDateTime fin);

    Optional<Repas> findByIdAndUserId(Long id, Long userId);
}
