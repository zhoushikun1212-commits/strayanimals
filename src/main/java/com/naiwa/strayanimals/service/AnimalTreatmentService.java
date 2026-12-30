package com.naiwa.strayanimals.service;

import com.naiwa.strayanimals.model.Animal;
import com.naiwa.strayanimals.model.AnimalTreatment;
import com.naiwa.strayanimals.model.Trait;
import com.naiwa.strayanimals.model.Treatment;
import com.naiwa.strayanimals.repository.AnimalRepository;
import com.naiwa.strayanimals.repository.AnimalTreatmentRepository;
import com.naiwa.strayanimals.repository.TraitRepository;
import com.naiwa.strayanimals.repository.TreatmentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class AnimalTreatmentService {

    private final AnimalTreatmentRepository animalTreatmentRepository;
    private final AnimalRepository animalRepository;
    private final TreatmentRepository treatmentRepository;
    private final TraitRepository traitRepository;

    public AnimalTreatmentService(
            AnimalTreatmentRepository animalTreatmentRepository,
            AnimalRepository animalRepository,
            TreatmentRepository treatmentRepository,
            TraitRepository traitRepository) {
        this.animalTreatmentRepository = animalTreatmentRepository;
        this.animalRepository = animalRepository;
        this.treatmentRepository = treatmentRepository;
        this.traitRepository = traitRepository;
    }

    public List<Treatment> getAllTreatments() {
        return treatmentRepository.findAll();
    }

    public List<Trait> getAllTraits() {
        return traitRepository.findAllByOrderByNameAsc();
    }

    public List<AnimalTreatment> getTreatmentsForAnimal(Long animalId) {
        return animalTreatmentRepository.findByAnimalIdOrderByTreatedOnDesc(animalId);
    }

    /**
     * Records a completed medical, vaccination, or neuter treatment for an animal.
     * Does not enforce min_age_months so treatments performed earlier by a vet can be recorded normally.
     */
    @Transactional
    public AnimalTreatment recordTreatment(
            Long animalId,
            Long treatmentId,
            LocalDate treatedOn,
            String clinic,
            String note) {
        Animal animal = animalRepository.findById(animalId)
                .orElseThrow(() -> new IllegalArgumentException("Animal not found with id: " + animalId));
        Treatment treatment = treatmentRepository.findById(treatmentId)
                .orElseThrow(() -> new IllegalArgumentException("Treatment not found with id: " + treatmentId));

        LocalDate date = (treatedOn != null) ? treatedOn : LocalDate.now();
        if (date.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Treatment date cannot be in the future.");
        }

        // Prevent duplicate treatment records for the same animal on the same date (uq_animal_treatment_day)
        if (animalTreatmentRepository.existsByAnimalIdAndTreatmentIdAndTreatedOn(animalId, treatmentId, date)) {
            throw new IllegalStateException("This treatment has already been recorded for this animal on " + date);
        }

        AnimalTreatment record = new AnimalTreatment();
        record.setAnimal(animal);
        record.setTreatment(treatment);
        record.setTreatedOn(date);
        record.setClinic(clinic);
        record.setNote(note);

        return animalTreatmentRepository.save(record);
    }

    @Transactional
    public void deleteTreatmentRecord(Long recordId) {
        if (!animalTreatmentRepository.existsById(recordId)) {
            throw new IllegalArgumentException("Treatment record not found with id: " + recordId);
        }
        animalTreatmentRepository.deleteById(recordId);
    }
}