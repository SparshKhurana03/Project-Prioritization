package com.portal.prioritisation.api.dto;

import com.portal.prioritisation.domain.ApprovalDecision;
import com.portal.prioritisation.domain.BenefitType;
import com.portal.prioritisation.domain.BusinessUnit;
import com.portal.prioritisation.domain.ProjectFeedback;
import com.portal.prioritisation.domain.ProjectRequest;
import com.portal.prioritisation.domain.ProjectStatus;
import com.portal.prioritisation.domain.ProjectTask;
import com.portal.prioritisation.domain.RequestType;
import com.portal.prioritisation.domain.RequiredFor;
import com.portal.prioritisation.domain.RequirementsAssessment;
import com.portal.prioritisation.domain.RequirementsDocumentRef;
import com.portal.prioritisation.domain.ScoreCard;
import com.portal.prioritisation.domain.Sponsor;
import com.portal.prioritisation.domain.StatusChange;
import com.portal.prioritisation.domain.TaskStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Full read model of one project, as returned by every project endpoint. */
public record ProjectResponse(
        UUID id,
        String requesterName,
        BusinessUnit businessUnit,
        String department,
        RequiredFor requiredFor,
        RequestType requestType,
        String requirementsSummary,
        LocalDate requiredBy,
        Sponsor sponsor,
        Set<BenefitType> benefits,
        Instant createdAt,
        ProjectStatus status,
        Instant submittedAt,
        RequirementsAssessment assessment,
        ScoreCard scoreCard,
        List<ApprovalDecision> decisions,
        String pickedBy,
        Instant pickedAt,
        RequirementsDocumentRef requirementsDocument,
        List<Task> tasks,
        BigDecimal progressPercentage,
        boolean closed,
        Instant completedAt,
        ProjectFeedback feedback,
        List<StatusChange> history,
        List<String> allowedActions) {

    public record Task(UUID id, String title, String details, int estimatedDays, LocalDate dueDate,
                       TaskStatus status, Instant completedAt) {

        static Task from(ProjectTask t) {
            return new Task(t.getId(), t.getTitle(), t.getDetails(), t.getEstimatedDays(), t.getDueDate(),
                    t.getStatus(), t.getCompletedAt());
        }
    }

    public static ProjectResponse from(ProjectRequest r) {
        return new ProjectResponse(
                r.getId(),
                r.getRequesterName(),
                r.getBusinessUnit(),
                r.getDepartment(),
                r.getRequiredFor(),
                r.getRequestType(),
                r.getRequirementsSummary(),
                r.getRequiredBy(),
                r.getSponsor(),
                r.getBenefits(),
                r.getCreatedAt(),
                r.getStatus(),
                r.getSubmittedAt().orElse(null),
                r.getAssessment().orElse(null),
                r.getScoreCard().orElse(null),
                r.getDecisions(),
                r.getPickedBy().orElse(null),
                r.getPickedAt().orElse(null),
                r.getRequirementsDocument().orElse(null),
                r.getTasks().stream().map(Task::from).toList(),
                r.progressPercentage(),
                r.isClosed(),
                r.getCompletedAt().orElse(null),
                r.getFeedback().orElse(null),
                r.getHistory(),
                r.allowedActions());
    }
}