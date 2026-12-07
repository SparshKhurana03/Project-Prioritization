package com.portal.prioritisation.service;

import com.portal.prioritisation.domain.CriterionScores;
import com.portal.prioritisation.domain.PriorityBand;
import com.portal.prioritisation.domain.ScoreCard;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Objects;

/**
 * Weighted priority scoring.
 * priorityPercentage = sum(score x weight) / 5. Scores 5,4,4,3,4,5 must give exactly 84.00.
 */
public class PriorityCalculator {

    private final ScoringWeights weights;

    public PriorityCalculator() {
        this(ScoringWeights.DEFAULT);
    }

    public PriorityCalculator(ScoringWeights weights) {
        this.weights = Objects.requireNonNull(weights, "weights");
    }

    public BigDecimal calculatePercentage(CriterionScores scores) {
        // TODO(candidate): implement with BigDecimal; define scale and rounding explicitly.
        throw new UnsupportedOperationException("TODO: PriorityCalculator.calculatePercentage");
    }

    public ScoreCard scoreCard(CriterionScores scores, String evaluator, Instant scoredAt) {
        BigDecimal percentage = calculatePercentage(scores);
        return new ScoreCard(scores, percentage, PriorityBand.fromPercentage(percentage), evaluator, scoredAt);
    }

    public ScoringWeights getWeights() {
        return weights;
    }
}
