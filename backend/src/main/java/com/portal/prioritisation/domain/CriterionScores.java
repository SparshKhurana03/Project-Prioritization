package com.portal.prioritisation.domain;

/**
 * The six manual 1-5 criterion scores.
 *
 * TODO(candidate): reject any score outside 1-5.
 */
public record CriterionScores(
        int businessImpact,
        int strategicAlignment,
        int urgencyCompliance,
        int dataReadiness,
        int feasibilitySkills,
        int reuseScale) {
}
