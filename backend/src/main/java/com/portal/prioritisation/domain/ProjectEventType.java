package com.portal.prioritisation.domain;

/** Types of domain events emitted across a project's lifecycle. */
public enum ProjectEventType {
    CREATED,
    SUBMITTED,
    REVIEW_STARTED,
    ASSESSED,
    SCORED,
    APPROVED,
    REJECTED,
    REWORK_REQUESTED,
    RESUBMITTED,
    PICKED,
    DOCUMENT_ATTACHED,
    TASK_ADDED,
    TASK_UPDATED,
    EXECUTION_STARTED,
    COMPLETED,
    FEEDBACK_RECORDED
}
