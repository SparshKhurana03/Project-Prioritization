package com.portal.prioritisation.domain;

import java.math.BigDecimal;

/**
 * Measurable annual value estimated during assessment.
 *
 * TODO(candidate): validate. Values must not be negative and at least one must be positive.
 *  Decide (and document) how a missing value is treated.
 */
public record BusinessValueEstimate(BigDecimal annualHoursSaved, BigDecimal annualCostSavedInr) {
}
