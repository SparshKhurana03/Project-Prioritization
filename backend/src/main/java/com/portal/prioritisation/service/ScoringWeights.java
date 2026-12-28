package com.portal.prioritisation.service;

import com.portal.prioritisation.exception.ProjectValidationException;

import java.util.ArrayList;
import java.util.List;

/** Criterion weights in percent. Defaults follow the brief. */
public record ScoringWeights(
        int businessImpact,
        int strategicAlignment,
        int urgencyCompliance,
        int dataReadiness,
        int feasibilitySkills,
        int reuseScale) {

    public static final ScoringWeights DEFAULT = new ScoringWeights(25, 20, 15, 15, 15, 10);

    public ScoringWeights {
        List<String> violations = new ArrayList<>();
        if (businessImpact < 0) violations.add("businessImpact weight must not be negative");
        if (strategicAlignment < 0) violations.add("strategicAlignment weight must not be negative");
        if (urgencyCompliance < 0) violations.add("urgencyCompliance weight must not be negative");
        if (dataReadiness < 0) violations.add("dataReadiness weight must not be negative");
        if (feasibilitySkills < 0) violations.add("feasibilitySkills weight must not be negative");
        if (reuseScale < 0) violations.add("reuseScale weight must not be negative");
        int total = businessImpact + strategicAlignment + urgencyCompliance
                + dataReadiness + feasibilitySkills + reuseScale;
        if (total != 100) {
            violations.add("scoring weights must sum to 100 (got " + total + ")");
        }
        if (!violations.isEmpty()) {
            throw new ProjectValidationException("ScoringWeights", violations);
        }
    }
}
