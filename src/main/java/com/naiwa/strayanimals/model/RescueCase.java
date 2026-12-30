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
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

/**
 * Model: one row of the rescue_cases table.
 * The status has no setter. It only changes through assignTo, markRescued and close.
 */
@Entity
@Table(name = "rescue_cases")
public class RescueCase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Who reported the animal. LAZY: the user is loaded only when it is needed. */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reporter_id", updatable = false)
    private User reporter;

    /** Empty until a volunteer takes the case. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "volunteer_id")
    private User volunteer;

    @NotBlank(message = "Please enter the location")
    @Size(max = 200)
    private String location;

    @NotBlank(message = "Please describe the animal")
    @Size(max = 1000)
    private String description;

    @Size(max = 255)
    private String photoPath;

    @Enumerated(EnumType.STRING)
    private CaseStatus status = CaseStatus.REPORTED;

    @Column(updatable = false)
    private LocalDateTime reportedAt = LocalDateTime.now();

    private LocalDateTime rescuedAt;

    public RescueCase() {
        // JPA needs a constructor without parameters.
    }

    /** REPORTED to ASSIGNED: a volunteer takes the case. */
    public void assignTo(User newVolunteer) {
        if (status != CaseStatus.REPORTED) {
            throw new IllegalStateException("Only a reported case can be taken.");
        }
        if (newVolunteer == null) {
            throw new IllegalArgumentException("A volunteer is required.");
        }
        volunteer = newVolunteer;
        status = CaseStatus.ASSIGNED;
    }

    /** ASSIGNED to RESCUED: the animal is safe, so its record can be created. */
    public void markRescued() {
        if (status != CaseStatus.ASSIGNED) {
            throw new IllegalStateException("Only an assigned case can be marked as rescued.");
        }
        status = CaseStatus.RESCUED;
        rescuedAt = LocalDateTime.now();
    }

    /** Ends a case without a rescue, for example when the animal was not found. */
    public void close() {
        if (status != CaseStatus.REPORTED && status != CaseStatus.ASSIGNED) {
            throw new IllegalStateException("Only an unfinished case can be closed.");
        }
        status = CaseStatus.CLOSED;
    }

    public Long getId() {
        return id;
    }

    public User getReporter() {
        return reporter;
    }

    public void setReporter(User reporter) {
        this.reporter = reporter;
    }

    public User getVolunteer() {
        return volunteer;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getPhotoPath() {
        return photoPath;
    }

    public void setPhotoPath(String photoPath) {
        this.photoPath = photoPath;
    }

    public CaseStatus getStatus() {
        return status;
    }

    public LocalDateTime getReportedAt() {
        return reportedAt;
    }

    public LocalDateTime getRescuedAt() {
        return rescuedAt;
    }
}
