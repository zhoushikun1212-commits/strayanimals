package com.naiwa.strayanimals.service;

import com.naiwa.strayanimals.form.AdoptionForm;
import com.naiwa.strayanimals.model.*;
import com.naiwa.strayanimals.repository.AdoptionApplicationRepository;
import com.naiwa.strayanimals.repository.AnimalRepository;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class AdoptionService {
    private final AdoptionApplicationRepository applications;
    private final AnimalRepository animals;
    private final AnimalService care;
    private final UserService users;

    public AdoptionService(AdoptionApplicationRepository applications, AnimalRepository animals,
                           AnimalService care, UserService users) {
        this.applications = applications;
        this.animals = animals;
        this.care = care;
        this.users = users;
    }

    private User adopter() {
        User user = users.getCurrentUser();
        if (!user.isActive() || user.getRole() != Role.ADOPTER) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return user;
    }

    public List<AdoptionApplication> mine() {
        return applications.findByApplicantIdOrderBySubmittedAtDesc(adopter().getId());
    }

    public AdoptionApplication own(Long id) {
        Long userId = adopter().getId();
        return applications.findById(id)
                .filter(a -> userId.equals(a.getApplicant().getId()))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private AdoptionApplication pending(Long id) {
        AdoptionApplication a = own(id);
        if (a.getStatus() != ApplicationStatus.PENDING) {
            throw new IllegalArgumentException("Only pending applications can be changed.");
        }
        return a;
    }

    public AdoptionApplication prepare(Long animalId, Long editId) {
        User user = adopter();
        if (!user.isCanAdopt()) {
            throw new IllegalArgumentException("Your adoption privileges are suspended. Reason: " + user.getSuspendReason());
        }
        AdoptionApplication a;
        if (editId == null) {
            Animal animal = animals.findById(animalId)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
            if (applications.existsByAnimalIdAndApplicantIdAndStatus(
                    animalId, user.getId(), ApplicationStatus.PENDING)) {
                throw new IllegalArgumentException("You already have a pending application for this animal.");
            }
            a = new AdoptionApplication();
            a.setAnimal(animal);
            a.setApplicant(user);
        } else {
            a = pending(editId);
        }
        if (!"AVAILABLE".equals(a.getAnimal().getStatus())) {
            throw new IllegalArgumentException("This animal is no longer available.");
        }
        return a;
    }

    public boolean needsDate(Animal animal) {
        return care.requiresNeuterAgreement(animal);
    }

    @Transactional
    public void save(Long animalId, Long editId, AdoptionForm form) {
        AdoptionApplication a = prepare(animalId, editId);
        boolean required = needsDate(a.getAnimal());
        if (required && form.getNeuterDueOn() == null) {
            throw new IllegalArgumentException("Choose a planned neutering date.");
        }
        form.applyTo(a, required);
        applications.save(a);
    }

    @Transactional
    public void withdraw(Long id) {
        applications.delete(pending(id));
    }
}
