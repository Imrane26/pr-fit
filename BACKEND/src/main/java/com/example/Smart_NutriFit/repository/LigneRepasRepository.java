package com.example.Smart_NutriFit.repository;

import com.example.Smart_NutriFit.entity.LigneRepas;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LigneRepasRepository extends JpaRepository<LigneRepas, Long> {

    List<LigneRepas> findByRepasId(Long repasId);
}
