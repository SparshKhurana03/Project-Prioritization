package com.portal.prioritisation.exception;

import com.portal.prioritisation.domain.ProjectStatus;

import java.util.UUID;

/** Thrown when a workflow operation is not allowed in the project's current state. */
public class ProjectLifecycleException extends RuntimeException {

    private final UUID projectId;
    private final ProjectStatus currentStatus;
    private final String operation;

    public ProjectLifecycleException(UUID projectId, ProjectStatus currentStatus, String operation, String reason) {
        super("Cannot %s project %s in status %s: %s".formatted(operation, projectId, currentStatus, reason));
        this.projectId = projectId;
        this.currentStatus = currentStatus;
        this.operation = operation;
    }

    public UUID getProjectId() { return projectId; }

    public ProjectStatus getCurrentStatus() { return currentStatus; }

    public String getOperation() { return operation; }
}
