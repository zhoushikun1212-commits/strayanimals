package com.naiwa.strayanimals.service;

import com.naiwa.strayanimals.model.*;
import com.naiwa.strayanimals.repository.AdoptionApplicationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

@Service
public class AdoptionReviewService {
    private final AdoptionApplicationRepository applications;
    private final UserService users;
    private final AnimalService care;

    public AdoptionReviewService(AdoptionApplicationRepository applications,
                                 UserService users, AnimalService care) {
        this.applications = applications;
        this.users = users;
        this.care = care;
    }

    public AdoptionApplication find(Long id) {
        return applications.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @Transactional
    public void decide(Long id, String decision, String note) {
        User admin = users.getCurrentUser();
        if (admin == null || !admin.isActive() || admin.getRole() != Role.ADMIN) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        AdoptionApplication app = find(id);
        if (app.getStatus() != ApplicationStatus.PENDING) {
            throw new IllegalStateException("This application has already been reviewed.");
        }
        if ("REJECT".equals(decision)) {
            app.reject(admin, note);
            return;
        }
        if (!"APPROVE".equals(decision)) {
            throw new IllegalStateException("Choose a valid decision.");
        }
        Animal animal = app.getAnimal();
        User applicant = app.getApplicant();
        if (!"AVAILABLE".equals(animal.getStatus())) {
            throw new IllegalStateException("This animal is no longer available.");
        }
        if (!applicant.isActive() || !applicant.isCanAdopt() || applicant.getRole() != Role.ADOPTER) {
            throw new IllegalStateException("This applicant is no longer eligible to adopt.");
        }
        if (care.requiresNeuterAgreement(animal) && app.getNeuterDueOn() == null) {
            throw new IllegalStateException("A planned neutering date is required.");
        }
        var pending = applications.findByAnimalIdAndStatus(animal.getId(), ApplicationStatus.PENDING);
        app.approve(admin, note);
        animal.setStatus("ADOPTED");
        for (var other : pending) {
            if (!id.equals(other.getId())) {
                other.reject(admin, "Another application was approved for this animal.");
            }
        }
    }
}
