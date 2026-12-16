package com.example.Smart_NutriFit.repository;

import com.example.Smart_NutriFit.entity.Equipement;
import com.example.Smart_NutriFit.entity.Gym;
import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public final class GymSpecification {

    private GymSpecification() {
    }

    public static Specification<Gym> filterBy(String ville, BigDecimal prixMax, String equipement) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (ville != null && !ville.trim().isEmpty()) {
                predicates.add(cb.equal(cb.lower(root.get("ville")), ville.trim().toLowerCase()));
            }

            if (prixMax != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("prixMensuel"), prixMax));
            }

            if (equipement != null && !equipement.trim().isEmpty()) {
                Join<Gym, Equipement> equipementJoin = root.join("equipements", JoinType.INNER);
                predicates.add(cb.like(cb.lower(equipementJoin.get("nom")), "%" + equipement.trim().toLowerCase() + "%"));
                if (query != null) {
                    query.distinct(true);
                }
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
