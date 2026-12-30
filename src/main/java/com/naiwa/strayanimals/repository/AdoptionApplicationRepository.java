package com.naiwa.strayanimals.repository;

import com.naiwa.strayanimals.model.AdoptionApplication;
import com.naiwa.strayanimals.model.ApplicationStatus;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** ORM access to the adoption_applications table. */
public interface AdoptionApplicationRepository extends JpaRepository<AdoptionApplication, Long> {

    /** "My applications" page, newest first. */
    List<AdoptionApplication> findByApplicantIdOrderBySubmittedAtDesc(Long applicantId);

    /** The other pending applications that must be rejected after an approval (R3). */
    List<AdoptionApplication> findByAnimalIdAndStatus(Long animalId, ApplicationStatus status);

    /** True when the user already has a pending application for this animal (R4). */
    boolean existsByAnimalIdAndApplicantIdAndStatus(Long animalId, Long applicantId, ApplicationStatus status);
}
