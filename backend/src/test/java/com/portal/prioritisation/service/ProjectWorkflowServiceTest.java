package com.portal.prioritisation.service;

import com.portal.prioritisation.MutableClock;
import com.portal.prioritisation.domain.ProjectStatus;
import com.portal.prioritisation.exception.ProjectLifecycleException;
import com.portal.prioritisation.repository.InMemoryProjectRequestRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static com.portal.prioritisation.TestData.validBuilder;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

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

    @Test @Disabled("TODO(candidate)") void scenario02_missingSponsorOrEmptyBenefitsRejected() { }
    @Test @Disabled("TODO(candidate)") void scenario03_longSummaryOrNonFutureDateRejected() { }
    @Test @Disabled("TODO(candidate)") void scenario04_submitAndStartReviewSetSubmittedAt() { }
    @Test @Disabled("TODO(candidate)") void scenario05_invalidAssessmentRejected() { }
    @Test @Disabled("TODO(candidate)") void scenario07_scoreWithoutAssessmentRejected() { }
    @Test @Disabled("TODO(candidate)") void scenario08_approveBeforeScoringRejected() { }
    @Test @Disabled("TODO(candidate)") void scenario09_pickRejectedRequestRejected() { }
    @Test @Disabled("TODO(candidate)") void scenario10_startExecutionWithoutDocumentOrTasksRejected() { }
    @Test @Disabled("TODO(candidate)") void scenario11_progressIsZeroFiftyHundred() { }
    @Test @Disabled("TODO(candidate)") void scenario12_completeBelowHundredRejected() { }
    @Test @Disabled("TODO(candidate)") void scenario13_completeAtHundredThenTerminal() { }
    @Test @Disabled("TODO(candidate)") void scenario14_backlogTieBreaks() { }
}
