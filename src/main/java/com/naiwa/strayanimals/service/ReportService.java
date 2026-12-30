package com.naiwa.strayanimals.service;

import com.naiwa.strayanimals.form.ReportForm;
import com.naiwa.strayanimals.model.*;
import com.naiwa.strayanimals.repository.AdoptionApplicationRepository;
import com.naiwa.strayanimals.repository.AnimalRepository;
import com.naiwa.strayanimals.repository.ReportRepository;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
@Transactional(readOnly = true)
public class ReportService {
    private final ReportRepository reports;
    private final AnimalRepository animals;
    private final AdoptionApplicationRepository applications;
    private final UserService users;
    private final PhotoService photos;

    public ReportService(ReportRepository reports, AnimalRepository animals,
                         AdoptionApplicationRepository applications, UserService users, PhotoService photos) {
        this.reports = reports;
        this.animals = animals;
        this.applications = applications;
        this.users = users;
        this.photos = photos;
    }

    private User currentUser(boolean adminOnly) {
        User user = users.getCurrentUser();
        if (!user.isActive() || (adminOnly && user.getRole() != Role.ADMIN)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
        }
        return user;
    }

    private AdoptionApplication approvedAdoption(Long animalId) {
        Animal animal = animals.findById(animalId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (!"ADOPTED".equals(animal.getStatus())) {
            throw new IllegalStateException("Only adopted animals can be reported.");
        }
        var matches = applications.findByAnimalIdAndStatus(animalId, ApplicationStatus.APPROVED);
        if (matches.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        if (matches.size() != 1) {
            throw new IllegalStateException("The adoption record needs an administrator's review.");
        }
        return matches.get(0);
    }

    public String animalName(Long animalId) {
        currentUser(false);
        return approvedAdoption(animalId).getAnimal().getName();
    }

    @Transactional
    public void submit(Long animalId, ReportForm form) {
        User reporter = currentUser(false);
        var application = approvedAdoption(animalId);
        String text = form.description();
        if (text == null || text.isBlank() || text.length() > 1000) {
            throw new IllegalArgumentException("Describe your concern in up to 1000 characters.");
        }
        String photo = photos.save(form.photo());
        reports.save(new Report(application, reporter, text.strip(), photo));
    }

    public List<Report> search(ReportStatus status) {
        currentUser(true);
        return reports.search(status);
    }

    public Map<ReportStatus, Long> counts() {
        currentUser(true);
        var totals = new EnumMap<ReportStatus, Long>(ReportStatus.class);
        for (ReportStatus status : ReportStatus.values()) {
            totals.put(status, reports.countByStatus(status));
        }
        return totals;
    }

    public Report detail(Long id) {
        currentUser(true);
        return reports.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @Transactional
    public void review(Long id, boolean confirm, String note) {
        User admin = currentUser(true);
        Report report = reports.findForReview(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        if (confirm) {
            report.confirm(admin, note);
        } else {
            report.dismiss(admin, note);
        }
    }
}
