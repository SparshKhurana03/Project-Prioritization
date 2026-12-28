package com.portal.prioritisation.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

/** Immutable domain event recorded whenever a project changes state or records key activity. */
public record ProjectEvent(
        UUID id,
        UUID projectId,
        String projectSummary,
        ProjectEventType eventType,
        ProjectStatus fromStatus,
        ProjectStatus toStatus,
        String actor,
        String details,
        Instant occurredAt) {

    public ProjectEvent {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(projectId, "projectId");
        Objects.requireNonNull(eventType, "eventType");
        Objects.requireNonNull(toStatus, "toStatus");
        Objects.requireNonNull(occurredAt, "occurredAt");
        projectSummary = projectSummary == null ? "" : projectSummary;
        actor = (actor == null || actor.isBlank()) ? "system" : actor.strip();
        details = details == null ? "" : details.strip();
    }
}
