package com.example.Smart_NutriFit.repository;

import com.example.Smart_NutriFit.entity.Seance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface SeanceRepository extends JpaRepository<Seance, Long> {

    List<Seance> findByUserIdOrderByDateHeureDesc(Long userId);

    List<Seance> findTop5ByUserIdOrderByDateHeureDesc(Long userId);

    List<Seance> findByUserIdAndExerciceIdOrderByDateHeureAsc(Long userId, Long exerciceId);

    List<Seance> findByUserIdAndDateHeureBetweenOrderByDateHeureDesc(Long userId, LocalDateTime debut, LocalDateTime fin);

    Optional<Seance> findByIdAndUserId(Long id, Long userId);
}
