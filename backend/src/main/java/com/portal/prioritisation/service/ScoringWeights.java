package com.portal.prioritisation.service;

/** Criterion weights in percent. Defaults follow the brief. */
public record ScoringWeights(
        int businessImpact,
        int strategicAlignment,
        int urgencyCompliance,
        int dataReadiness,
        int feasibilitySkills,
        int reuseScale) {

    public static final ScoringWeights DEFAULT = new ScoringWeights(25, 20, 15, 15, 15, 10);
}
