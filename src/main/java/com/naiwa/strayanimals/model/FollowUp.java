package com.naiwa.strayanimals.model;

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
import jakarta.persistence.Table;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Model: one row of the follow_ups table, a check on an adopted animal.
 * The status has no setter. It only changes through submit, review and markMissed.
 */
@Entity
@Table(name = "follow_ups")
public class FollowUp {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** The approved adoption. The animal and the adopter are found through it. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "application_id", updatable = false)
    private AdoptionApplication application;

    @Column(updatable = false)
    private LocalDate dueOn;

    private LocalDateTime submittedAt;

    @Size(max = 1000)
    private String conditionNote;

    @Size(max = 255)
    private String photoPath;

    @Enumerated(EnumType.STRING)
    private FollowUpStatus status = FollowUpStatus.WAITING;

    /** The administrator who checked it. Empty until then. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewer_id")
    private User reviewer;

    protected FollowUp() {
        // JPA needs a constructor without parameters.
    }

    public FollowUp(AdoptionApplication application, LocalDate dueOn) {
        this.application = application;
        this.dueOn = dueOn;
    }

    /** WAITING to SUBMITTED: the adopter tells us how the animal is doing. */
    public void submit(String note, String photo) {
        if (status != FollowUpStatus.WAITING) {
            throw new IllegalStateException("This follow-up was already submitted.");
        }
        conditionNote = note;
        photoPath = photo;
        submittedAt = LocalDateTime.now();
        status = FollowUpStatus.SUBMITTED;
    }

    /** SUBMITTED to PASSED or PROBLEM: an administrator checks the answer. */
    public void review(User admin, boolean passed) {
        if (status != FollowUpStatus.SUBMITTED) {
            throw new IllegalStateException("Only a submitted follow-up can be reviewed.");
        }
        reviewer = admin;
        status = passed ? FollowUpStatus.PASSED : FollowUpStatus.PROBLEM;
    }

    /** WAITING to PROBLEM: the due date has passed and the adopter did not answer. */
    public void markMissed(User admin) {
        if (!isOverdue()) {
            throw new IllegalStateException("Only an overdue follow-up can be marked as a problem.");
        }
        reviewer = admin;
        status = FollowUpStatus.PROBLEM;
    }

    /** Calculated from the due date, so it is not stored in the table. */
    public boolean isOverdue() {
        return status == FollowUpStatus.WAITING && dueOn.isBefore(LocalDate.now());
    }

    public Long getId() {
        return id;
    }

    public AdoptionApplication getApplication() {
        return application;
    }

    public LocalDate getDueOn() {
        return dueOn;
    }

    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }

    public String getConditionNote() {
        return conditionNote;
    }

    public String getPhotoPath() {
        return photoPath;
    }

    public FollowUpStatus getStatus() {
        return status;
    }

    public User getReviewer() {
        return reviewer;
    }
}
