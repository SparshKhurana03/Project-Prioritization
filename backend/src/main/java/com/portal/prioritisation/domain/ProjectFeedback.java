package com.portal.prioritisation.domain;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Optional post-completion feedback.
 *
 * TODO(candidate): validation and its logic.
 */
public record ProjectFeedback(
        BigDecimal actualTimeSavedHours,
        BigDecimal actualCostSavedInr,
        String comment,
        int numberOfUsers,
        BigDecimal adoptionPercentage,
        Instant recordedAt) {
}
