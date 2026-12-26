package com.portal.prioritisation.domain;

import com.portal.prioritisation.exception.ProjectValidationException;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** A unit of work inside a project. */
public class ProjectTask {

    private final UUID id;
    private final String title;
    private final String details;
    private final int estimatedDays;
    private final LocalDate dueDate;
    private TaskStatus status;
    private Instant completedAt;

    private ProjectTask(String title, String details, int estimatedDays, LocalDate dueDate) {
        this.id = UUID.randomUUID();
        this.title = title.trim();
        this.details = details;
        this.estimatedDays = estimatedDays;
        this.dueDate = dueDate;
        this.status = TaskStatus.TODO;
    }

    public static ProjectTask create(String title, String details, int estimatedDays, LocalDate dueDate) {
        List<String> violations = new ArrayList<>();
        if (title == null || title.isBlank()) {
            violations.add("title is required");
        }
        if (estimatedDays <= 0) {
            violations.add("estimatedDays must be positive");
        }
        if (dueDate == null) {
            violations.add("dueDate is required");
        }
        if (!violations.isEmpty()) {
            throw new ProjectValidationException("ProjectTask", violations);
        }
        return new ProjectTask(title, details, estimatedDays, dueDate);
    }

    boolean canTransitionTo(TaskStatus next) {
        if (next == null) {
            return false;
        }
        if (this.status == next) {
            return true;
        }
        return switch (this.status) {
            case TODO -> next == TaskStatus.IN_PROGRESS || next == TaskStatus.DONE;
            case IN_PROGRESS -> next == TaskStatus.DONE;
            case DONE -> false;
        };
    }

    void transitionTo(TaskStatus next, Instant at) {
        if (this.status == next) {
            return;
        }
        this.status = next;
        if (next == TaskStatus.DONE) {
            this.completedAt = at;
        }
    }

    public boolean isDone() { return status == TaskStatus.DONE; }

    public UUID getId() { return id; }

    public String getTitle() { return title; }

    public String getDetails() { return details; }

    public int getEstimatedDays() { return estimatedDays; }

    public LocalDate getDueDate() { return dueDate; }

    public TaskStatus getStatus() { return status; }

    public Instant getCompletedAt() { return completedAt; }
}
