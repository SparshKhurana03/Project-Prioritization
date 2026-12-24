package com.portal.prioritisation.domain;

import com.portal.prioritisation.MutableClock;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static com.portal.prioritisation.TestData.validBuilder;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProjectRequestBuilderTest {

    private final MutableClock clock = MutableClock.startingAt("2026-01-05T04:30:00Z");

    @Test
    void validRequestIsDraftWithIdAndNoSubmissionTime() {
        ProjectRequest request = validBuilder(clock).build();

        assertNotNull(request.getId());
        assertEquals(ProjectStatus.DRAFT, request.getStatus());
        assertTrue(request.getSubmittedAt().isEmpty(), "submittedAt is set when submitted, not when drafted");
    }

    @Test
    void callerCannotChangeBenefitsAfterBuild() {
        Set<BenefitType> benefits = new HashSet<>(Set.of(BenefitType.TIME_SAVING));
        ProjectRequest request = validBuilder(clock).benefits(benefits).build();

        benefits.add(BenefitType.COST_SAVING);

        assertEquals(Set.of(BenefitType.TIME_SAVING), request.getBenefits());
        assertThrows(UnsupportedOperationException.class, () -> request.getBenefits().add(BenefitType.COST_SAVING));
        assertThrows(UnsupportedOperationException.class, () -> request.getTasks().clear());
    }
}
