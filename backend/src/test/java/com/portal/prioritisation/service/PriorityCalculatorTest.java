package com.portal.prioritisation.service;

import com.portal.prioritisation.domain.CriterionScores;
import com.portal.prioritisation.domain.PriorityBand;
import com.portal.prioritisation.exception.ProjectValidationException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PriorityCalculatorTest {

    private final PriorityCalculator calculator = new PriorityCalculator();

    @Test
    void briefExampleScoresEightyFourPercentHigh() {
        BigDecimal pct = calculator.calculatePercentage(new CriterionScores(5, 4, 4, 3, 4, 5));

        assertEquals(new BigDecimal("84.00"), pct); // BigDecimal.equals compares scale too
        assertEquals(PriorityBand.HIGH, PriorityBand.fromPercentage(pct));
    }

    @Test
    void bandBoundariesAndMinMaxScores() {
        assertEquals(new BigDecimal("20.00"), calculator.calculatePercentage(new CriterionScores(1, 1, 1, 1, 1, 1)));
        assertEquals(PriorityBand.LOW, PriorityBand.fromPercentage(new BigDecimal("20.00")));
        assertEquals(new BigDecimal("100.00"), calculator.calculatePercentage(new CriterionScores(5, 5, 5, 5, 5, 5)));
        assertEquals(PriorityBand.CRITICAL, PriorityBand.fromPercentage(new BigDecimal("100.00")));

        assertEquals(PriorityBand.CRITICAL, PriorityBand.fromPercentage(new BigDecimal("85.00")));
        assertEquals(PriorityBand.HIGH, PriorityBand.fromPercentage(new BigDecimal("84.99")));
        assertEquals(PriorityBand.HIGH, PriorityBand.fromPercentage(new BigDecimal("70.00")));
        assertEquals(PriorityBand.MEDIUM, PriorityBand.fromPercentage(new BigDecimal("69.99")));
        assertEquals(PriorityBand.MEDIUM, PriorityBand.fromPercentage(new BigDecimal("50.00")));
        assertEquals(PriorityBand.LOW, PriorityBand.fromPercentage(new BigDecimal("49.99")));
        assertEquals(PriorityBand.LOW, PriorityBand.fromPercentage(new BigDecimal("0.00")));
    }

    @Test
    void invalidScoresAndPercentagesRejected() {
        ProjectValidationException ex = assertThrows(ProjectValidationException.class,
                () -> new CriterionScores(0, 6, 3, 3, 3, 3));
        assertEquals(2, ex.getViolations().size());

        assertThrows(ProjectValidationException.class, () -> PriorityBand.fromPercentage(null));
        assertThrows(ProjectValidationException.class, () -> PriorityBand.fromPercentage(new BigDecimal("-0.01")));
        assertThrows(ProjectValidationException.class, () -> PriorityBand.fromPercentage(new BigDecimal("100.01")));

        assertThrows(ProjectValidationException.class, () -> new ScoringWeights(20, 20, 15, 15, 15, 10));
        assertThrows(ProjectValidationException.class, () -> new ScoringWeights(-5, 30, 20, 20, 20, 15));
    }
}
