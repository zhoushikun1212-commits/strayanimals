package com.naiwa.strayanimals.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

/** Model: one row of the users table. fullName maps to full_name automatically. */
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 100)
    private String fullName;

    @NotBlank
    @Email
    @Size(max = 120)
    private String email;

    /** BCrypt hash. The real password is never stored. */
    @NotBlank
    private String passwordHash;

    @Size(max = 20)
    private String phone;

    /** Stored as text (ADMIN, VOLUNTEER, ADOPTER), not as a number. */
    @NotNull
    @Enumerated(EnumType.STRING)
    private Role role = Role.ADOPTER;

    private boolean active = true;

    private boolean canAdopt = true;

    /** Required by the database when canAdopt is false. */
    @Size(max = 500)
    private String suspendReason;

    @Size(max = 500)
    private String appealNote;

    @Column(updatable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    public User() {
        // JPA needs a constructor without parameters.
    }

    public Long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public boolean isCanAdopt() {
        return canAdopt;
    }

    public void setCanAdopt(boolean canAdopt) {
        this.canAdopt = canAdopt;
    }

    public String getSuspendReason() {
        return suspendReason;
    }

    public void setSuspendReason(String suspendReason) {
        this.suspendReason = suspendReason;
    }

    public String getAppealNote() {
        return appealNote;
    }

    public void setAppealNote(String appealNote) {
        this.appealNote = appealNote;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
