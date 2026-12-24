package com.portal.prioritisation.service;

import com.portal.prioritisation.MutableClock;
import com.portal.prioritisation.domain.BusinessValueEstimate;
import com.portal.prioritisation.domain.CriterionScores;
import com.portal.prioritisation.domain.PriorityBand;
import com.portal.prioritisation.domain.ProjectRequest;
import com.portal.prioritisation.domain.ProjectStatus;
import com.portal.prioritisation.domain.RequirementsAssessment;
import com.portal.prioritisation.exception.ProjectLifecycleException;
import com.portal.prioritisation.exception.ProjectValidationException;
import com.portal.prioritisation.repository.InMemoryProjectRequestRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

import static com.portal.prioritisation.TestData.assessment;
import static com.portal.prioritisation.TestData.validBuilder;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Workflow tests. The brief (section 11) lists 14 minimum scenarios; a few are here,
 * the rest are yours to write. Feel free to reorganise these classes.
 */
class ProjectWorkflowServiceTest {

    private MutableClock clock;
    private ProjectWorkflowService service;

    @BeforeEach
    void setUp() {
        clock = MutableClock.startingAt("2026-01-05T04:30:00Z");
        service = new ProjectWorkflowService(new InMemoryProjectRequestRepository(), new PriorityCalculator(), clock);
    }

    private UUID draft() {
        return service.register(validBuilder(clock).build()).getId();
    }

    @Test
    void submitMovesDraftToSubmitted() {
        UUID id = draft();
        assertEquals(ProjectStatus.SUBMITTED, service.submit(id).getStatus());
    }

    @Test
    void submittingTwiceIsRejected() {
        UUID id = draft();
        service.submit(id);
        assertThrows(ProjectLifecycleException.class, () -> service.submit(id));
    }

    @Test
    void startReviewOnDraftIsRejected() {
        UUID id = draft();
        ProjectLifecycleException ex = assertThrows(ProjectLifecycleException.class, () -> service.startReview(id));
        assertEquals(ProjectStatus.DRAFT, ex.getCurrentStatus());
        assertEquals("startReview", ex.getOperation());
    }

    @Test
    void scenario02_missingSponsorOrEmptyBenefitsRejected() {
        ProjectValidationException ex = assertThrows(ProjectValidationException.class, () ->
                validBuilder(clock)
                        .sponsor(null)
                        .benefits(Set.of())
                        .department("   ")
                        .build());

        assertEquals(3, ex.getViolations().size());
        assertTrue(ex.getViolations().stream().anyMatch(v -> v.contains("sponsor")));
        assertTrue(ex.getViolations().stream().anyMatch(v -> v.contains("benefits")));
        assertTrue(ex.getViolations().stream().anyMatch(v -> v.contains("department")));
    }

    @Test
    void scenario03_longSummaryOrNonFutureDateRejected() {
        String words501 = "word ".repeat(501).strip();
        LocalDate today = LocalDate.now(clock);

        ProjectValidationException ex = assertThrows(ProjectValidationException.class, () ->
                validBuilder(clock)
                        .requirementsSummary(words501)
                        .requiredBy(today)
                        .build());

        assertEquals(2, ex.getViolations().size());
        assertTrue(ex.getViolations().stream().anyMatch(v -> v.contains("500 words")));
        assertTrue(ex.getViolations().stream().anyMatch(v -> v.contains("future date")));

        // Boundary: exactly 500 words and tomorrow should succeed.
        ProjectRequest boundaryValid = validBuilder(clock)
                .requirementsSummary("word ".repeat(500).strip())
                .requiredBy(today.plusDays(1))
                .build();
        assertEquals(ProjectStatus.DRAFT, boundaryValid.getStatus());
    }
    @Test
    void scenario04_submitAndStartReviewSetSubmittedAt() {
        UUID id = draft();
        assertTrue(service.get(id).getSubmittedAt().isEmpty());

        clock.advance(Duration.ofHours(2));
        Instant submittedTime = clock.instant();
        ProjectRequest submitted = service.submit(id);
        assertEquals(ProjectStatus.SUBMITTED, submitted.getStatus());
        assertEquals(submittedTime, submitted.getSubmittedAt().orElseThrow());

        clock.advance(Duration.ofDays(1));
        ProjectRequest reviewing = service.startReview(id);
        assertEquals(ProjectStatus.UNDER_REVIEW, reviewing.getStatus());
        assertEquals(submittedTime, reviewing.getSubmittedAt().orElseThrow());
    }
    @Test
    void scenario05_invalidAssessmentRejected() {
        BusinessValueEstimate validValue = new BusinessValueEstimate(null, new BigDecimal("50000"));
        assertEquals(BigDecimal.ZERO, validValue.annualHoursSaved());

        assertThrows(ProjectValidationException.class,
                () -> new BusinessValueEstimate(BigDecimal.ZERO, BigDecimal.ZERO));
        assertThrows(ProjectValidationException.class,
                () -> new BusinessValueEstimate(null, null));
        assertThrows(ProjectValidationException.class,
                () -> new BusinessValueEstimate(new BigDecimal("-1"), new BigDecimal("100")));

        // Feasibility 0 and 6 rejected, negative cost rejected, non-positive daysNeeded rejected
        assertThrows(ProjectValidationException.class,
                () -> new RequirementsAssessment("Scope", 0, validValue, 5, BigDecimal.ZERO, "Ravi", clock.instant()));
        assertThrows(ProjectValidationException.class,
                () -> new RequirementsAssessment("Scope", 6, validValue, 5, BigDecimal.ZERO, "Ravi", clock.instant()));

        ProjectValidationException multi = assertThrows(ProjectValidationException.class,
                () -> new RequirementsAssessment(" ", 6, null, 0, new BigDecimal("-10"), "", null));
        assertEquals(7, multi.getViolations().size());
    }
    @Test
    void scenario07_scoreWithoutAssessmentRejected() {
        UUID id = draft();
        service.submit(id);
        service.startReview(id);

        ProjectLifecycleException ex = assertThrows(ProjectLifecycleException.class,
                () -> service.score(id, new CriterionScores(5, 4, 4, 3, 4, 5), "Ravi"));
        assertEquals(id, ex.getProjectId());
        assertEquals(ProjectStatus.UNDER_REVIEW, ex.getCurrentStatus());
        assertEquals("score", ex.getOperation());

        // Recording an assessment allows scoring to succeed and produce 84.00 / HIGH.
        service.recordAssessment(id, assessment(clock));
        ProjectRequest scored = service.score(id, new CriterionScores(5, 4, 4, 3, 4, 5), "Ravi");
        assertEquals(ProjectStatus.SCORED, scored.getStatus());
        assertEquals(new BigDecimal("84.00"), scored.getScoreCard().orElseThrow().percentage());
        assertEquals(PriorityBand.HIGH, scored.getScoreCard().orElseThrow().band());
    }
    @Test @Disabled("TODO(candidate)") void scenario08_approveBeforeScoringRejected() { }
    @Test @Disabled("TODO(candidate)") void scenario09_pickRejectedRequestRejected() { }
    @Test @Disabled("TODO(candidate)") void scenario10_startExecutionWithoutDocumentOrTasksRejected() { }
    @Test @Disabled("TODO(candidate)") void scenario11_progressIsZeroFiftyHundred() { }
    @Test @Disabled("TODO(candidate)") void scenario12_completeBelowHundredRejected() { }
    @Test @Disabled("TODO(candidate)") void scenario13_completeAtHundredThenTerminal() { }
    @Test @Disabled("TODO(candidate)") void scenario14_backlogTieBreaks() { }
}
