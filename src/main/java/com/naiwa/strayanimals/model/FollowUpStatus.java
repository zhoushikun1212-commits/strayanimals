package com.naiwa.strayanimals.model;

/** Progress of a follow-up. The names match the CHECK constraint on follow_ups.status. */
public enum FollowUpStatus {
    WAITING,
    SUBMITTED,
    PASSED,
    PROBLEM
}
