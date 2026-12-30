package com.naiwa.strayanimals.repository;

import com.naiwa.strayanimals.model.AnimalTreatment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface AnimalTreatmentRepository extends JpaRepository<AnimalTreatment, Long> {

    // Retrieve all medical and neuter records for an animal ordered by date descending
    List<AnimalTreatment> findByAnimalIdOrderByTreatedOnDesc(Long animalId);

    // Check whether an animal has already received a specific treatment
    boolean existsByAnimalIdAndTreatmentId(Long animalId, Long treatmentId);

    // Prevent duplicate treatment entries for the same animal on the same date (uq_animal_treatment_day)
    boolean existsByAnimalIdAndTreatmentIdAndTreatedOn(Long animalId, Long treatmentId, LocalDate treatedOn);
}