package com.portal.prioritisation.domain;

import com.portal.prioritisation.exception.ProjectValidationException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

/**
 * Optional post-completion feedback capturing actual outcomes without overwriting estimates.
 */
public record ProjectFeedback(
        BigDecimal actualTimeSavedHours,
        BigDecimal actualCostSavedInr,
        String comment,
        int numberOfUsers,
        BigDecimal adoptionPercentage,
        Instant recordedAt) {

    private static final BigDecimal HUNDRED = new BigDecimal("100");

    public ProjectFeedback {
        List<String> violations = new ArrayList<>();
        if (actualTimeSavedHours != null && actualTimeSavedHours.signum() < 0) {
            violations.add("actualTimeSavedHours must not be negative");
        }
        if (actualCostSavedInr != null && actualCostSavedInr.signum() < 0) {
            violations.add("actualCostSavedInr must not be negative");
        }
        if (numberOfUsers < 0) {
            violations.add("numberOfUsers must not be negative");
        }
        if (comment != null && comment.length() > 1000) {
            violations.add("comment must not exceed 1000 characters");
        }
        if (adoptionPercentage != null
                && (adoptionPercentage.signum() < 0 || adoptionPercentage.compareTo(HUNDRED) > 0)) {
            violations.add("adoptionPercentage must be between 0 and 100");
        }
        if (recordedAt == null) {
            violations.add("recordedAt is required");
        }
        if (!violations.isEmpty()) {
            throw new ProjectValidationException("ProjectFeedback", violations);
        }
    }
}
