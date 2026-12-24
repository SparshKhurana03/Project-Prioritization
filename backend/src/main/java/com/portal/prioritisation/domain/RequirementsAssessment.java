package com.portal.prioritisation.domain;

import com.portal.prioritisation.exception.ProjectValidationException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Clarified scope recorded by an evaluator during UNDER_REVIEW state.
 */
public record RequirementsAssessment(
        String summary,
        Integer feasibilityScore,
        BusinessValueEstimate businessValue,
        Integer daysNeeded,
        BigDecimal costOfImplementation,
        String evaluator,
        Instant assessedAt) {

    public RequirementsAssessment {
        List<String> violations = new ArrayList<>();
        if (summary == null || summary.isBlank()) {
            violations.add("summary is required");
        }
        if (feasibilityScore == null || feasibilityScore < 1 || feasibilityScore > 5) {
            violations.add("feasibilityScore must be between 1 and 5");
        }
        if (businessValue == null) {
            violations.add("businessValue is required");
        }
        if (daysNeeded == null || daysNeeded <= 0) {
            violations.add("daysNeeded must be a positive integer");
        }
        if (costOfImplementation == null || costOfImplementation.compareTo(BigDecimal.ZERO) < 0) {
            violations.add("costOfImplementation must not be negative");
        }
        if (evaluator == null || evaluator.isBlank()) {
            violations.add("evaluator is required");
        }
        if (assessedAt == null) {
            violations.add("assessedAt is required");
        }
        if (!violations.isEmpty()) {
            throw new ProjectValidationException("RequirementsAssessment", violations);
        }

        summary = summary.strip();
        evaluator = evaluator.strip();
    }
}
