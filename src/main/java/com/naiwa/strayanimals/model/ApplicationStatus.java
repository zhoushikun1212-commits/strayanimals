package com.naiwa.strayanimals.model;

/** Decision on an adoption application. The names match the CHECK constraint on adoption_applications.status. */
public enum ApplicationStatus {
    PENDING,
    APPROVED,
    REJECTED
}
