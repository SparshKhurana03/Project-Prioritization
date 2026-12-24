package com.portal.prioritisation.domain;

import com.portal.prioritisation.exception.ProjectValidationException;

import java.util.ArrayList;
import java.util.List;

/**
 * The six manual 1-5 criterion scores.
 */
public record CriterionScores(
        int businessImpact,
        int strategicAlignment,
        int urgencyCompliance,
        int dataReadiness,
        int feasibilitySkills,
        int reuseScale) {

    public CriterionScores {
        List<String> violations = new ArrayList<>();
        checkRange(violations, "businessImpact", businessImpact);
        checkRange(violations, "strategicAlignment", strategicAlignment);
        checkRange(violations, "urgencyCompliance", urgencyCompliance);
        checkRange(violations, "dataReadiness", dataReadiness);
        checkRange(violations, "feasibilitySkills", feasibilitySkills);
        checkRange(violations, "reuseScale", reuseScale);
        if (!violations.isEmpty()) {
            throw new ProjectValidationException("CriterionScores", violations);
        }
    }

    private static void checkRange(List<String> violations, String name, int value) {
        if (value < 1 || value > 5) {
            violations.add(name + " must be between 1 and 5");
        }
    }
}
