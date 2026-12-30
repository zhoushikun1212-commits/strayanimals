package com.naiwa.strayanimals.service;

import com.naiwa.strayanimals.model.Animal;
import com.naiwa.strayanimals.model.CaseStatus;
import com.naiwa.strayanimals.model.RescueCase;
import com.naiwa.strayanimals.model.Trait;
import com.naiwa.strayanimals.model.Treatment;
import com.naiwa.strayanimals.repository.AnimalRepository;
import com.naiwa.strayanimals.repository.AnimalTreatmentRepository;
import com.naiwa.strayanimals.repository.TraitRepository;
import com.naiwa.strayanimals.repository.TreatmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class AnimalService {

    private final AnimalRepository animalRepository;
    private final TraitRepository traitRepository;
    private final TreatmentRepository treatmentRepository;
    private final AnimalTreatmentRepository animalTreatmentRepository;

    public AnimalService(
            AnimalRepository animalRepository,
            TraitRepository traitRepository,
            TreatmentRepository treatmentRepository,
            AnimalTreatmentRepository animalTreatmentRepository) {
        this.animalRepository = animalRepository;
        this.traitRepository = traitRepository;
        this.treatmentRepository = treatmentRepository;
        this.animalTreatmentRepository = animalTreatmentRepository;
    }

    public List<Animal> getAllAnimals() {
        return animalRepository.findAll();
    }

    public Animal getAnimalById(Long id) {
        return animalRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Animal not found with id: " + id));
    }

    public List<Animal> searchAvailableAnimals(String species, String sex, Long traitId) {
        return animalRepository.searchAvailableAnimals(species, sex, traitId);
    }

    public List<Animal> getAnimalsByStatus(String status) {
        return animalRepository.findByStatusOrderByCreatedAtDesc(status);
    }

    @Transactional
    public Animal createAnimal(Animal animal, List<Long> traitIds) {
        RescueCase rescueCase = animal.getRescueCase();
        if (rescueCase == null || rescueCase.getStatus() != CaseStatus.RESCUED) {
            throw new IllegalStateException("An animal record needs a rescued case.");
        }
        animal.setStatus("IN_CARE");
        if (animal.getSex() == null || animal.getSex().isBlank()) {
            animal.setSex("UNKNOWN");
        }
        if (traitIds != null && !traitIds.isEmpty()) {
            Set<Trait> traits = new HashSet<>(traitRepository.findAllById(traitIds));
            animal.setTraits(traits);
        }
        return animalRepository.save(animal);
    }

    @Transactional
    public Animal updateAnimal(Long id, Animal updatedData, List<Long> traitIds) {
        Animal existing = getAnimalById(id);
        existing.setName(updatedData.getName());
        existing.setSpecies(updatedData.getSpecies());
        existing.setSex(updatedData.getSex() != null && !updatedData.getSex().isBlank()
                ? updatedData.getSex() : "UNKNOWN");
        existing.setBirthDate(updatedData.getBirthDate());
        existing.setDescription(updatedData.getDescription());
        if (updatedData.getPhotoPath() != null && !updatedData.getPhotoPath().isBlank()) {
            existing.setPhotoPath(updatedData.getPhotoPath());
        }
        if (traitIds != null) {
            existing.setTraits(new HashSet<>(traitRepository.findAllById(traitIds)));
        } else {
            existing.setTraits(new HashSet<>());
        }
        return animalRepository.save(existing);
    }

    @Transactional
    public void deleteAnimal(Long id) {
        Animal animal = getAnimalById(id);
        animalRepository.delete(animal);
    }

    public List<String> getMissingRequiredTreatments(Animal animal) {
        List<String> missing = new ArrayList<>();
        Integer ageMonths = calculateAgeInMonths(animal.getBirthDate());
        for (Treatment treatment : treatmentRepository.findByRequiredTrue()) {
            Integer minAge = treatment.getMinAgeMonths();
            boolean canWait = "Neuter".equalsIgnoreCase(treatment.getName())
                    && minAge != null && ageMonths != null && ageMonths < minAge;
            if (!canWait && !animalTreatmentRepository.existsByAnimalIdAndTreatmentId(
                    animal.getId(), treatment.getId())) {
                missing.add(treatment.getName());
            }
        }
        return missing;
    }

    /**
     * R1: every required treatment must be recorded.
     * Only the neuter treatment can wait, and only when the animal is known to be too young.
     */
    public boolean hasCompletedRequiredTreatments(Animal animal) {
        return getMissingRequiredTreatments(animal).isEmpty();
    }

    /**
     * Evaluates whether an unneutered animal requires a neuter agreement due date upon adoption.
     * The 6-month group setting applies only to this adoption rule and never blocks recording earlier treatments.
     */
    public boolean requiresNeuterAgreement(Animal animal) {
        Treatment neuterTreatment = treatmentRepository.findByNameIgnoreCase("Neuter")
                .or(() -> treatmentRepository.findByNameIgnoreCase("Spay/Neuter"))
                .orElse(null);
        if (neuterTreatment == null) {
            return false;
        }
        boolean alreadyNeutered = animalTreatmentRepository.existsByAnimalIdAndTreatmentId(
                animal.getId(), neuterTreatment.getId());
        if (alreadyNeutered) {
            return false;
        }
        int thresholdMonths = neuterTreatment.getMinAgeMonths() != null ? neuterTreatment.getMinAgeMonths() : 6;
        Integer ageMonths = calculateAgeInMonths(animal.getBirthDate());
        return ageMonths == null || ageMonths < thresholdMonths;
    }

    @Transactional
    public Animal markAsAvailable(Long animalId) {
        Animal animal = getAnimalById(animalId);
        if ("ADOPTED".equals(animal.getStatus())) {
            throw new IllegalStateException("Adopted animal cannot be set back to AVAILABLE directly.");
        }
        if (!hasCompletedRequiredTreatments(animal)) {
            throw new IllegalStateException("Animal has not completed all required treatments for its age.");
        }
        animal.setStatus("AVAILABLE");
        return animalRepository.save(animal);
    }

    public Integer calculateAgeInMonths(LocalDate birthDate) {
        if (birthDate == null) {
            return null;
        }
        return Period.between(birthDate, LocalDate.now()).getYears() * 12
                + Period.between(birthDate, LocalDate.now()).getMonths();
    }
}
