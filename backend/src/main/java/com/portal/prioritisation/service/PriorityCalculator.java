package com.portal.prioritisation.service;

import com.portal.prioritisation.domain.CriterionScores;
import com.portal.prioritisation.domain.PriorityBand;
import com.portal.prioritisation.domain.ScoreCard;
import com.portal.prioritisation.exception.ProjectValidationException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.Objects;

/**
 * Weighted priority scoring.
 * priorityPercentage = sum(score x weight) / 5. Scores 5,4,4,3,4,5 must give exactly 84.00.
 */
public class PriorityCalculator {

    private static final BigDecimal MAX_SCORE = BigDecimal.valueOf(5);
    private final ScoringWeights weights;

    public PriorityCalculator() {
        this(ScoringWeights.DEFAULT);
    }

    public PriorityCalculator(ScoringWeights weights) {
        this.weights = Objects.requireNonNull(weights, "weights");
    }

    public BigDecimal calculatePercentage(CriterionScores scores) {
        if (scores == null) {
            throw new ProjectValidationException("CriterionScores", "scores are required");
        }
        BigDecimal weightedSum = BigDecimal.valueOf(scores.businessImpact()).multiply(BigDecimal.valueOf(weights.businessImpact()))
                .add(BigDecimal.valueOf(scores.strategicAlignment()).multiply(BigDecimal.valueOf(weights.strategicAlignment())))
                .add(BigDecimal.valueOf(scores.urgencyCompliance()).multiply(BigDecimal.valueOf(weights.urgencyCompliance())))
                .add(BigDecimal.valueOf(scores.dataReadiness()).multiply(BigDecimal.valueOf(weights.dataReadiness())))
                .add(BigDecimal.valueOf(scores.feasibilitySkills()).multiply(BigDecimal.valueOf(weights.feasibilitySkills())))
                .add(BigDecimal.valueOf(scores.reuseScale()).multiply(BigDecimal.valueOf(weights.reuseScale())));
        return weightedSum.divide(MAX_SCORE, 2, RoundingMode.HALF_UP);
    }

    public ScoreCard scoreCard(CriterionScores scores, String evaluator, Instant scoredAt) {
        BigDecimal percentage = calculatePercentage(scores);
        return new ScoreCard(scores, percentage, PriorityBand.fromPercentage(percentage), evaluator, scoredAt);
    }

    public ScoringWeights getWeights() {
        return weights;
    }
}
