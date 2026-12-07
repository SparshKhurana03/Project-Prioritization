package com.portal.prioritisation.domain;

public enum ProjectStatus {
    DRAFT, SUBMITTED, UNDER_REVIEW, SCORED, APPROVED, REJECTED, REWORK_REQUIRED,
    PICKED, READY_FOR_EXECUTION, IN_PROGRESS, COMPLETED;

    public boolean isTerminal() {
        return this == REJECTED || this == COMPLETED;
    }
}
