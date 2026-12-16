package com.example.Smart_NutriFit.repository;

import com.example.Smart_NutriFit.entity.Avis;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AvisRepository extends JpaRepository<Avis, Long> {

    List<Avis> findByGymIdOrderByDateCreationDesc(Long gymId);

    boolean existsByUserIdAndGymId(Long userId, Long gymId);

    void deleteByGymId(Long gymId);

    @Query("SELECT COALESCE(AVG(a.note), 0.0) FROM Avis a WHERE a.gym.id = :gymId")
    Double calculerMoyennePourGym(@Param("gymId") Long gymId);
}
