package com.portal.prioritisation.domain;

import java.math.BigDecimal;

public enum PriorityBand {
    CRITICAL, HIGH, MEDIUM, LOW;

    /**
     * 85.00-100.00 CRITICAL, 70.00-84.99 HIGH, 50.00-69.99 MEDIUM, 0.00-49.99 LOW.
     */
    public static PriorityBand fromPercentage(BigDecimal percentage) {
        // TODO(candidate)
        throw new UnsupportedOperationException("TODO: PriorityBand.fromPercentage");
    }
}
