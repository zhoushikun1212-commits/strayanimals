package com.naiwa.strayanimals.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Model: one row of the adoption_applications table.
 * The status has no setter. It only changes through approve and reject.
 */
@Entity
@Table(name = "adoption_applications")
public class AdoptionApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** LAZY: the animal is loaded only when it is needed. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "animal_id", updatable = false)
    private Animal animal;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "applicant_id", updatable = false)
    private User applicant;

    @NotNull(message = "Please choose a housing type")
    @Enumerated(EnumType.STRING)
    private HousingType housingType;

    private boolean hasExperience;

    @Size(max = 200)
    private String currentPets;

    @NotBlank(message = "Please explain why you want to adopt")
    @Size(max = 1000)
    private String reason;

    @AssertTrue(message = "You must agree to the adoption terms")
    private boolean agreedTerms;

    /** Agreed neuter date. Needed only when the animal is too young to be neutered. */
    private LocalDate neuterDueOn;

    @Enumerated(EnumType.STRING)
    private ApplicationStatus status = ApplicationStatus.PENDING;

    @Size(max = 1000)
    private String interviewNote;

    /** The administrator who made the decision. Empty while the application is pending. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewer_id")
    private User reviewer;

    @Column(updatable = false)
    private LocalDateTime submittedAt = LocalDateTime.now();

    private LocalDateTime reviewedAt;

    /** Saved together with the application, because of the cascade. */
    @OneToMany(mappedBy = "application", cascade = CascadeType.ALL)
    @OrderBy("dueOn")
    private List<FollowUp> followUps = new ArrayList<>();

    public AdoptionApplication() {
        // JPA needs a constructor without parameters.
    }

    /** PENDING to APPROVED. Also plans follow-ups after one week, one month and three months (R3). */
    public void approve(User admin, String note) {
        decide(ApplicationStatus.APPROVED, admin, note);
        LocalDate today = LocalDate.now();
        followUps.add(new FollowUp(this, today.plusWeeks(1)));
        followUps.add(new FollowUp(this, today.plusMonths(1)));
        followUps.add(new FollowUp(this, today.plusMonths(3)));
    }

    /** PENDING to REJECTED. */
    public void reject(User admin, String note) {
        decide(ApplicationStatus.REJECTED, admin, note);
    }

    /** Every decision records who made it and when (R10). */
    private void decide(ApplicationStatus decision, User admin, String note) {
        if (status != ApplicationStatus.PENDING) {
            throw new IllegalStateException("Only a pending application can be reviewed.");
        }
        if (admin == null) {
            throw new IllegalArgumentException("A reviewer is required.");
        }
        status = decision;
        reviewer = admin;
        interviewNote = note;
        reviewedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Animal getAnimal() {
        return animal;
    }

    public void setAnimal(Animal animal) {
        this.animal = animal;
    }

    public User getApplicant() {
        return applicant;
    }

    public void setApplicant(User applicant) {
        this.applicant = applicant;
    }

    public HousingType getHousingType() {
        return housingType;
    }

    public void setHousingType(HousingType housingType) {
        this.housingType = housingType;
    }

    public boolean isHasExperience() {
        return hasExperience;
    }

    public void setHasExperience(boolean hasExperience) {
        this.hasExperience = hasExperience;
    }

    public String getCurrentPets() {
        return currentPets;
    }

    public void setCurrentPets(String currentPets) {
        this.currentPets = currentPets;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public boolean isAgreedTerms() {
        return agreedTerms;
    }

    public void setAgreedTerms(boolean agreedTerms) {
        this.agreedTerms = agreedTerms;
    }

    public LocalDate getNeuterDueOn() {
        return neuterDueOn;
    }

    public void setNeuterDueOn(LocalDate neuterDueOn) {
        this.neuterDueOn = neuterDueOn;
    }

    public ApplicationStatus getStatus() {
        return status;
    }

    public String getInterviewNote() {
        return interviewNote;
    }

    public User getReviewer() {
        return reviewer;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public LocalDateTime getReviewedAt() {
        return reviewedAt;
    }

    public List<FollowUp> getFollowUps() {
        return followUps;
    }
}
