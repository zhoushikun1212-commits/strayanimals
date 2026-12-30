package com.naiwa.strayanimals.repository;

import com.naiwa.strayanimals.model.Animal;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface AnimalRepository extends JpaRepository<Animal, Long> {

    List<Animal> findByStatusOrderByCreatedAtDesc(String status);

    List<Animal> findByStatusAndSpeciesOrderByCreatedAtDesc(String status, String species);

    List<Animal> findByRescueCaseId(Long rescueCaseId);

    long countByStatus(String status);

    @Query("""
        SELECT DISTINCT a FROM Animal a
        LEFT JOIN a.traits t
        WHERE a.status = 'AVAILABLE'
          AND (:species IS NULL OR :species = '' OR a.species = :species)
          AND (:sex IS NULL OR :sex = '' OR a.sex = :sex)
          AND (:traitId IS NULL OR t.id = :traitId)
        ORDER BY a.createdAt DESC
    """)
    List<Animal> searchAvailableAnimals(
        @Param("species") String species,
        @Param("sex") String sex,
        @Param("traitId") Long traitId
    );

    /** The entity graph loads the traits and treatments in the same query, so the list has no N+1 problem. */
    @EntityGraph(attributePaths = {"traits", "treatments"})
    @Query("""
        SELECT DISTINCT a FROM Animal a
        LEFT JOIN a.traits t
        WHERE (:status IS NULL OR :status = '' OR a.status = :status)
          AND (:species IS NULL OR :species = '' OR a.species = :species)
          AND (:traitId IS NULL OR t.id = :traitId)
        ORDER BY a.createdAt DESC
    """)
    List<Animal> searchAnimals(
        @Param("status") String status,
        @Param("species") String species,
        @Param("traitId") Long traitId
    );
}
