package com.portal.prioritisation.service;

import com.portal.prioritisation.domain.CriterionScores;
import com.portal.prioritisation.domain.PriorityBand;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PriorityCalculatorTest {

    private final PriorityCalculator calculator = new PriorityCalculator();

    @Test
    void briefExampleScoresEightyFourPercentHigh() {
        BigDecimal pct = calculator.calculatePercentage(new CriterionScores(5, 4, 4, 3, 4, 5));

        assertEquals(new BigDecimal("84.00"), pct); // BigDecimal.equals compares scale too
        assertEquals(PriorityBand.HIGH, PriorityBand.fromPercentage(pct));
    }

    // TODO(candidate): band boundaries (84.99 / 85.00, 69.99 / 70.00, 49.99 / 50.00), min and max scores.
}
