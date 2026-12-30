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
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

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
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Animal not found"));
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
        return findMissing(animal, treatmentRepository.findByRequiredTrue());
    }

    /** The missing treatments of a whole list. The required treatments are read only once. */
    public Map<Long, List<String>> getMissingRequiredTreatments(List<Animal> animals) {
        List<Treatment> required = treatmentRepository.findByRequiredTrue();
        Map<Long, List<String>> missing = new LinkedHashMap<>();
        for (Animal animal : animals) {
            missing.put(animal.getId(), findMissing(animal, required));
        }
        return missing;
    }

    private List<String> findMissing(Animal animal, List<Treatment> required) {
        Set<Long> done = animal.getTreatments().stream()
                .map(record -> record.getTreatment().getId())
                .collect(Collectors.toSet());
        List<String> missing = new ArrayList<>();
        Integer ageMonths = calculateAgeInMonths(animal.getBirthDate());
        for (Treatment treatment : required) {
            Integer minAge = treatment.getMinAgeMonths();
            boolean canWait = "Neuter".equalsIgnoreCase(treatment.getName())
                    && minAge != null && ageMonths != null && ageMonths < minAge;
            if (!canWait && !done.contains(treatment.getId())) {
                missing.add(treatment.getName());
            }
        }
        return missing;
    }

    public boolean hasCompletedRequiredTreatments(Animal animal) {
        return getMissingRequiredTreatments(animal).isEmpty();
    }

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
