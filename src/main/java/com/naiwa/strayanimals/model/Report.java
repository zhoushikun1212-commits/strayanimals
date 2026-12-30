package com.naiwa.strayanimals.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "reports")
public class Report {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "application_id")
    private AdoptionApplication application;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "reporter_id")
    private User reporter;

    @Column(nullable = false, length = 1000)
    private String description;
    private String photoPath;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ReportStatus status = ReportStatus.OPEN;

    @Column(length = 1000)
    private String adminNote;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "handler_id")
    private User handler;

    @Column(updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime handledAt;

    protected Report() {}

    public Report(AdoptionApplication application, User reporter, String description, String photoPath) {
        this.application = application;
        this.reporter = reporter;
        this.description = description;
        this.photoPath = photoPath;
    }

    public void confirm(User admin, String note) {
        decide(ReportStatus.CONFIRMED, admin, note);
    }

    public void dismiss(User admin, String note) {
        decide(ReportStatus.DISMISSED, admin, note);
    }

    private void decide(ReportStatus decision, User admin, String note) {
        if (status != ReportStatus.OPEN) {
            throw new IllegalStateException("This report has already been reviewed.");
        }
        if (admin == null || !admin.isActive() || admin.getRole() != Role.ADMIN) {
            throw new IllegalArgumentException("An active administrator must review the report.");
        }
        if (note == null || note.isBlank() || note.length() > 1000) {
            throw new IllegalArgumentException("Enter a review note of up to 1000 characters.");
        }
        status = decision;
        handler = admin;
        handledAt = LocalDateTime.now();
        adminNote = note.strip();
    }

    public Long getId() { return id; }
    public AdoptionApplication getApplication() { return application; }
    public User getReporter() { return reporter; }
    public String getDescription() { return description; }
    public String getPhotoPath() { return photoPath; }
    public ReportStatus getStatus() { return status; }
    public String getAdminNote() { return adminNote; }
    public User getHandler() { return handler; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public LocalDateTime getHandledAt() { return handledAt; }
}
