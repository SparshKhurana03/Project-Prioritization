package com.portal.prioritisation.domain;

import com.portal.prioritisation.exception.ProjectValidationException;

import java.time.Instant;
import java.time.LocalDate;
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
        this.title = title;
        this.details = details;
        this.estimatedDays = estimatedDays;
        this.dueDate = dueDate;
        this.status = TaskStatus.TODO;
    }

    public static ProjectTask create(String title, String details, int estimatedDays, LocalDate dueDate) {
        if (title == null || title.isBlank()) {
            throw new ProjectValidationException("ProjectTask", "title is required");
        }
        return new ProjectTask(title, details, estimatedDays, dueDate);
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }

    public void setCompletedAt(Instant completedAt) {
        this.completedAt = completedAt;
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
