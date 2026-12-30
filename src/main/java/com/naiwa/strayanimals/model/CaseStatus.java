package com.naiwa.strayanimals.model;

/** Progress of a rescue case. The names match the CHECK constraint on rescue_cases.status. */
public enum CaseStatus {
    REPORTED,
    ASSIGNED,
    RESCUED,
    CLOSED
}
