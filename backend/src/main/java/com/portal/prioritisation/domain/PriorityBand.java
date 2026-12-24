package com.portal.prioritisation.domain;

import com.portal.prioritisation.exception.ProjectValidationException;

import java.math.BigDecimal;

public enum PriorityBand {
    CRITICAL, HIGH, MEDIUM, LOW;

    private static final BigDecimal ZERO = BigDecimal.ZERO;
    private static final BigDecimal FIFTY = new BigDecimal("50.00");
    private static final BigDecimal SEVENTY = new BigDecimal("70.00");
    private static final BigDecimal EIGHTY_FIVE = new BigDecimal("85.00");
    private static final BigDecimal HUNDRED = new BigDecimal("100.00");

    /**
     * 85.00-100.00 CRITICAL, 70.00-84.99 HIGH, 50.00-69.99 MEDIUM, 0.00-49.99 LOW.
     */
    public static PriorityBand fromPercentage(BigDecimal percentage) {
        if (percentage == null || percentage.compareTo(ZERO) < 0 || percentage.compareTo(HUNDRED) > 0) {
            throw new ProjectValidationException("PriorityBand", "percentage must be between 0.00 and 100.00");
        }
        if (percentage.compareTo(EIGHTY_FIVE) >= 0) {
            return CRITICAL;
        }
        if (percentage.compareTo(SEVENTY) >= 0) {
            return HIGH;
        }
        if (percentage.compareTo(FIFTY) >= 0) {
            return MEDIUM;
        }
        return LOW;
    }
}
