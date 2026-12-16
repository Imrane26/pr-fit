package com.example.Smart_NutriFit.repository;

import com.example.Smart_NutriFit.entity.ErreurPosture;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ErreurPostureRepository extends JpaRepository<ErreurPosture, Long> {

    List<ErreurPosture> findBySeanceId(Long seanceId);

    @Query("SELECT e.typeErreur, SUM(e.frequence) FROM ErreurPosture e " +
           "WHERE e.seance.user.id = :userId " +
           "GROUP BY e.typeErreur " +
           "ORDER BY SUM(e.frequence) DESC")
    List<Object[]> findErreursFrequentesByUserId(@Param("userId") Long userId);
}
