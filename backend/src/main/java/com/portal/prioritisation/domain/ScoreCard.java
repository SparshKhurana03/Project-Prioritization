package com.portal.prioritisation.domain;

import java.math.BigDecimal;
import java.time.Instant;

/** Result of scoring: inputs, calculated percentage, band, evaluator and time. */
public record ScoreCard(
        CriterionScores scores,
        BigDecimal percentage,
        PriorityBand band,
        String evaluator,
        Instant scoredAt) {
}
