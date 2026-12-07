package com.portal.prioritisation.domain;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Clarified scope recorded by an evaluator during UNDER_REVIEW state.
 *
 * TODO(candidate): enforce the rules in the brief
 *  (summary required, feasibilityScore 1-5, daysNeeded positive, cost non-negative, evaluator required...).
 */
public record RequirementsAssessment(
        String summary,
        Integer feasibilityScore,
        BusinessValueEstimate businessValue,
        Integer daysNeeded,
        BigDecimal costOfImplementation,
        String evaluator,
        Instant assessedAt) {
}
