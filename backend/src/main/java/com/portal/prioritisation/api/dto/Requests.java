package com.portal.prioritisation.api.dto;

import com.portal.prioritisation.domain.BenefitType;
import com.portal.prioritisation.domain.BusinessUnit;
import com.portal.prioritisation.domain.RequestType;
import com.portal.prioritisation.domain.RequiredFor;
import com.portal.prioritisation.domain.SponsorType;
import com.portal.prioritisation.domain.TaskStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

/**
 * Request bodies of the REST API. They carry raw input only; every business rule is
 * validated once, in the domain, and reported as a 400 with the list of violations.
 */
public final class Requests {

    private Requests() {
    }

    public record CreateProject(
            String requesterName,
            BusinessUnit businessUnit,
            String department,
            RequiredFor requiredFor,
            RequestType requestType,
            String requirementsSummary,
            LocalDate requiredBy,
            SponsorType sponsorType,
            String sponsorName,
            Set<BenefitType> benefits) {
    }

    public record Assessment(
            String summary,
            Integer feasibilityScore,
            BigDecimal annualHoursSaved,
            BigDecimal annualCostSavedInr,
            Integer daysNeeded,
            BigDecimal costOfImplementation,
            String evaluator) {
    }

    public record Score(
            int businessImpact,
            int strategicAlignment,
            int urgencyCompliance,
            int dataReadiness,
            int feasibilitySkills,
            int reuseScale,
            String evaluator) {
    }

    public record DecisionBody(String decidedBy, String comment) {
    }

    public record Pick(String pickedBy) {
    }

    public record RequirementsDocument(
            String documentId,
            String fileName,
            String location,
            int version,
            String approvedBy) {
    }

    public record NewTask(String title, String details, int estimatedDays, LocalDate dueDate) {
    }

    public record TaskStatusChange(TaskStatus status) {
    }

    public record Feedback(
            BigDecimal actualTimeSavedHours,
            BigDecimal actualCostSavedInr,
            String comment,
            int numberOfUsers,
            BigDecimal adoptionPercentage) {
    }
}
