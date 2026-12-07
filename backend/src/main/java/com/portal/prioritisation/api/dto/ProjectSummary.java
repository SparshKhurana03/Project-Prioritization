package com.portal.prioritisation.api.dto;

import com.portal.prioritisation.domain.BusinessUnit;
import com.portal.prioritisation.domain.PriorityBand;
import com.portal.prioritisation.domain.ProjectRequest;
import com.portal.prioritisation.domain.ProjectStatus;
import com.portal.prioritisation.domain.RequestType;
import com.portal.prioritisation.domain.ScoreCard;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/** Row in the project list and the backlog. */
public record ProjectSummary(
        UUID id,
        String requesterName,
        BusinessUnit businessUnit,
        String department,
        RequestType requestType,
        String requirementsSummary,
        LocalDate requiredBy,
        ProjectStatus status,
        Instant submittedAt,
        BigDecimal priorityPercentage,
        PriorityBand priorityBand,
        Integer businessImpact,
        BigDecimal progressPercentage) {

    public static ProjectSummary from(ProjectRequest r) {
        ScoreCard card = r.getScoreCard().orElse(null);
        return new ProjectSummary(
                r.getId(),
                r.getRequesterName(),
                r.getBusinessUnit(),
                r.getDepartment(),
                r.getRequestType(),
                r.getRequirementsSummary(),
                r.getRequiredBy(),
                r.getStatus(),
                r.getSubmittedAt().orElse(null),
                card == null ? null : card.percentage(),
                card == null ? null : card.band(),
                card == null ? null : card.scores().businessImpact(),
                r.progressPercentage());
    }
}
