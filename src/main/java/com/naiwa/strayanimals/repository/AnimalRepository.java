package com.naiwa.strayanimals.repository;

import com.naiwa.strayanimals.model.Animal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface AnimalRepository extends JpaRepository<Animal, Long> {

    // Query animals by status ordered by creation time descending
    List<Animal> findByStatusOrderByCreatedAtDesc(String status);

    // Filter animals by status and species using index ix_animals_status_species
    List<Animal> findByStatusAndSpeciesOrderByCreatedAtDesc(String status, String species);

    // Find animals linked to a specific rescue case
    List<Animal> findByRescueCaseId(Long rescueCaseId);

    // Multi-criteria search for available animals in the adoption directory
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
}