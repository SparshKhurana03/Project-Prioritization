package com.portal.prioritisation.domain;

import com.portal.prioritisation.exception.ProjectValidationException;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Measurable annual value estimated during assessment.
 * Missing (null) values are treated as zero so an estimate may capture time savings,
 * cost savings, or both; neither may be negative and at least one must be positive.
 */
public record BusinessValueEstimate(BigDecimal annualHoursSaved, BigDecimal annualCostSavedInr) {

    public BusinessValueEstimate {
        BigDecimal hours = annualHoursSaved == null ? BigDecimal.ZERO : annualHoursSaved;
        BigDecimal cost = annualCostSavedInr == null ? BigDecimal.ZERO : annualCostSavedInr;

        List<String> violations = new ArrayList<>();
        if (hours.compareTo(BigDecimal.ZERO) < 0) {
            violations.add("annualHoursSaved must not be negative");
        }
        if (cost.compareTo(BigDecimal.ZERO) < 0) {
            violations.add("annualCostSavedInr must not be negative");
        }
        if (hours.compareTo(BigDecimal.ZERO) <= 0 && cost.compareTo(BigDecimal.ZERO) <= 0) {
            violations.add("at least one of annualHoursSaved or annualCostSavedInr must be positive");
        }
        if (!violations.isEmpty()) {
            throw new ProjectValidationException("BusinessValueEstimate", violations);
        }

        annualHoursSaved = hours;
        annualCostSavedInr = cost;
    }
}
