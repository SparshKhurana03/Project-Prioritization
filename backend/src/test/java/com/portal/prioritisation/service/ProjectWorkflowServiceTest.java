package com.portal.prioritisation.service;

import com.portal.prioritisation.MutableClock;
import com.portal.prioritisation.domain.CriterionScores;
import com.portal.prioritisation.domain.PriorityBand;
import com.portal.prioritisation.domain.ProjectFeedback;
import com.portal.prioritisation.domain.ProjectRequest;
import com.portal.prioritisation.domain.ProjectStatus;
import com.portal.prioritisation.domain.ProjectTask;
import com.portal.prioritisation.domain.ScoreCard;
import com.portal.prioritisation.domain.TaskStatus;
import com.portal.prioritisation.exception.ProjectLifecycleException;
import com.portal.prioritisation.exception.ProjectValidationException;
import com.portal.prioritisation.repository.InMemoryProjectRequestRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static com.portal.prioritisation.TestData.assessment;
import static com.portal.prioritisation.TestData.brd;
import static com.portal.prioritisation.TestData.scores;
import static com.portal.prioritisation.TestData.task;
import static com.portal.prioritisation.TestData.validBuilder;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Workflow tests. The brief (section 11) lists 14 minimum scenarios; Student 1 scenarios
 * remain disabled until intake/scoring are merged, and Student 2 scenarios are implemented here.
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

    /**
     * Test-only helper to place a project in SCORED until Student 1's recordAssessment() and score()
     * are merged, without breaking encapsulation on ProjectRequest.
     */
    private UUID scoredProject(BigDecimal percentage, CriterionScores criterionScores, LocalDate requiredBy) {
        ProjectRequest request = validBuilder(clock).requiredBy(requiredBy).build();
        UUID id = service.register(request).getId();
        service.submit(id);
        service.startReview(id);
        Instant now = clock.instant();
        ScoreCard card = new ScoreCard(criterionScores, percentage, PriorityBand.HIGH, "Ravi (IT-BA)", now);
        setField(request, "assessment", assessment(clock));
        setField(request, "scoreCard", card);
        setField(request, "status", ProjectStatus.SCORED);
        service.register(request);
        return id;
    }

    private static void setField(Object target, String name, Object value) {
        try {
            Field field = target.getClass().getDeclaredField(name);
            field.setAccessible(true);
            field.set(target, value);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to set test field " + name, e);
        }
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

    @Test @Disabled("TODO(student-1)") void scenario02_missingSponsorOrEmptyBenefitsRejected() { }
    @Test @Disabled("TODO(student-1)") void scenario03_longSummaryOrNonFutureDateRejected() { }

    @Test
    void scenario04_submitAndStartReviewSetSubmittedAt() {
        UUID id = draft();
        assertTrue(service.get(id).getSubmittedAt().isEmpty());

        Instant submittedAt = clock.instant();
        ProjectRequest submitted = service.submit(id);
        assertEquals(ProjectStatus.SUBMITTED, submitted.getStatus());
        assertEquals(submittedAt, submitted.getSubmittedAt().orElseThrow());

        clock.advance(Duration.ofHours(2));
        ProjectRequest underReview = service.startReview(id);
        assertEquals(ProjectStatus.UNDER_REVIEW, underReview.getStatus());
        assertEquals(submittedAt, underReview.getSubmittedAt().orElseThrow());
    }

    @Test @Disabled("TODO(student-1)") void scenario05_invalidAssessmentRejected() { }
    @Test @Disabled("TODO(student-1)") void scenario07_scoreWithoutAssessmentRejected() { }

    @Test
    void scenario08_approveBeforeScoringRejected() {
        UUID id = draft();
        service.submit(id);
        ProjectLifecycleException ex = assertThrows(ProjectLifecycleException.class,
                () -> service.approve(id, "Plant HOD", "Looks good"));
        assertEquals(ProjectStatus.SUBMITTED, ex.getCurrentStatus());
        assertEquals("approve", ex.getOperation());
    }

    @Test
    void scenario09_pickRejectedRequestRejected() {
        UUID id = scoredProject(new BigDecimal("84.00"), scores(5, 4, 4, 3, 4, 5), LocalDate.now(clock).plusMonths(2));
        ProjectRequest rejected = service.reject(id, "Plant HOD", "Out of scope for this quarter");
        assertEquals(ProjectStatus.REJECTED, rejected.getStatus());
        assertTrue(rejected.isClosed());

        ProjectLifecycleException ex = assertThrows(ProjectLifecycleException.class,
                () -> service.pickForBacklog(id, "IT-BA Lead"));
        assertEquals(ProjectStatus.REJECTED, ex.getCurrentStatus());
        assertEquals("pickForBacklog", ex.getOperation());
    }

    @Test
    void scenario10_startExecutionWithoutDocumentOrTasksRejected() {
        UUID id = scoredProject(new BigDecimal("84.00"), scores(5, 4, 4, 3, 4, 5), LocalDate.now(clock).plusMonths(2));
        service.approve(id, "Plant HOD", "Approved");
        service.pickForBacklog(id, "IT-BA Lead");

        assertThrows(ProjectLifecycleException.class, () -> service.startExecution(id));

        service.attachRequirementsDocument(id, brd(clock));
        assertEquals(ProjectStatus.READY_FOR_EXECUTION, service.get(id).getStatus());

        assertThrows(ProjectLifecycleException.class, () -> service.startExecution(id));

        service.addTask(id, task(clock, "Build ingestion job"));
        assertEquals(ProjectStatus.IN_PROGRESS, service.startExecution(id).getStatus());
    }

    @Test
    void scenario11_progressIsZeroFiftyHundred() {
        UUID id = scoredProject(new BigDecimal("84.00"), scores(5, 4, 4, 3, 4, 5), LocalDate.now(clock).plusMonths(2));
        service.approve(id, "Plant HOD", "Approved");
        service.pickForBacklog(id, "IT-BA Lead");
        service.attachRequirementsDocument(id, brd(clock));

        ProjectTask t1 = task(clock, "Extract data");
        ProjectTask t2 = task(clock, "Build dashboard");
        service.addTask(id, t1);
        service.addTask(id, t2);
        service.startExecution(id);

        assertEquals(new BigDecimal("0.00"), service.get(id).progressPercentage());

        service.updateTaskStatus(id, t1.getId(), TaskStatus.DONE);
        assertEquals(new BigDecimal("50.00"), service.get(id).progressPercentage());
        assertNotNull(service.get(id).getTasks().get(0).getCompletedAt());

        service.updateTaskStatus(id, t2.getId(), TaskStatus.DONE);
        assertEquals(new BigDecimal("100.00"), service.get(id).progressPercentage());
    }

    @Test
    void scenario12_completeBelowHundredRejected() {
        UUID id = scoredProject(new BigDecimal("84.00"), scores(5, 4, 4, 3, 4, 5), LocalDate.now(clock).plusMonths(2));
        service.approve(id, "Plant HOD", "Approved");
        service.pickForBacklog(id, "IT-BA Lead");
        service.attachRequirementsDocument(id, brd(clock));

        ProjectTask t1 = task(clock, "Task 1");
        ProjectTask t2 = task(clock, "Task 2");
        service.addTask(id, t1);
        service.addTask(id, t2);
        service.startExecution(id);
        service.updateTaskStatus(id, t1.getId(), TaskStatus.DONE);

        ProjectLifecycleException ex = assertThrows(ProjectLifecycleException.class, () -> service.completeProject(id));
        assertEquals(ProjectStatus.IN_PROGRESS, ex.getCurrentStatus());
        assertEquals("completeProject", ex.getOperation());
    }

    @Test
    void scenario13_completeAtHundredThenTerminal() {
        UUID id = scoredProject(new BigDecimal("84.00"), scores(5, 4, 4, 3, 4, 5), LocalDate.now(clock).plusMonths(2));
        service.approve(id, "Plant HOD", "Approved");
        service.pickForBacklog(id, "IT-BA Lead");
        service.attachRequirementsDocument(id, brd(clock));

        ProjectTask t1 = task(clock, "Build report");
        service.addTask(id, t1);
        service.startExecution(id);
        service.updateTaskStatus(id, t1.getId(), TaskStatus.IN_PROGRESS);
        service.updateTaskStatus(id, t1.getId(), TaskStatus.DONE);

        ProjectRequest completed = service.completeProject(id);
        assertEquals(ProjectStatus.COMPLETED, completed.getStatus());
        assertTrue(completed.isClosed());
        assertFalse(completed.getCompletedAt().isEmpty());

        assertThrows(ProjectLifecycleException.class, () -> service.completeProject(id));
        assertThrows(ProjectLifecycleException.class, () -> service.updateTaskStatus(id, t1.getId(), TaskStatus.TODO));

        ProjectFeedback feedback = new ProjectFeedback(
                new BigDecimal("480"), new BigDecimal("120000"), "Smooth adoption", 25,
                new BigDecimal("92.50"), clock.instant());
        assertEquals(feedback, service.recordFeedback(id, feedback).getFeedback().orElseThrow());
    }

    @Test
    void scenario14_backlogTieBreaks() {
        LocalDate later = LocalDate.now(clock).plusMonths(3);
        LocalDate earlier = LocalDate.now(clock).plusMonths(1);

        UUID lowScore = scoredProject(new BigDecimal("70.00"), scores(5, 4, 3, 3, 3, 3), earlier);
        clock.advance(Duration.ofMinutes(5));
        UUID highScoreLowImpact = scoredProject(new BigDecimal("84.00"), scores(4, 5, 4, 3, 4, 5), earlier);
        clock.advance(Duration.ofMinutes(5));
        UUID highScoreLaterDate = scoredProject(new BigDecimal("84.00"), scores(5, 4, 4, 3, 4, 5), later);
        clock.advance(Duration.ofMinutes(5));
        UUID highScoreLaterSubmit = scoredProject(new BigDecimal("84.00"), scores(5, 4, 4, 3, 4, 5), earlier);
        // Create an earlier-submitted project that ties score, impact, and requiredBy
        MutableClock earlierClock = MutableClock.startingAt("2026-01-05T04:00:00Z");
        ProjectRequest earlierReq = validBuilder(earlierClock).requiredBy(earlier).build();
        UUID earlierId = service.register(earlierReq).getId();
        earlierReq.submit(earlierClock.instant());
        earlierReq.startReview(earlierClock.instant());
        setField(earlierReq, "assessment", assessment(earlierClock));
        setField(earlierReq, "scoreCard", new ScoreCard(scores(5, 4, 4, 3, 4, 5), new BigDecimal("84.00"),
                PriorityBand.HIGH, "Ravi (IT-BA)", earlierClock.instant()));
        setField(earlierReq, "status", ProjectStatus.SCORED);
        service.register(earlierReq);

        for (UUID id : List.of(lowScore, highScoreLowImpact, highScoreLaterDate, highScoreLaterSubmit, earlierId)) {
            service.approve(id, "Plant HOD", "Approved");
        }
        service.pickForBacklog(highScoreLaterDate, "IT-BA Lead");

        List<UUID> actual = service.sortedBacklog().stream().map(ProjectRequest::getId).toList();
        assertEquals(List.of(earlierId, highScoreLaterSubmit, highScoreLaterDate, highScoreLowImpact, lowScore), actual);
    }

    @Test
    void reworkLoopReturnsToUnderReviewAndRequiresComment() {
        UUID id = scoredProject(new BigDecimal("68.00"), scores(3, 4, 3, 3, 4, 3), LocalDate.now(clock).plusMonths(2));
        assertThrows(ProjectValidationException.class, () -> service.requestRework(id, "Plant HOD", "  "));

        service.requestRework(id, "Plant HOD", "Need sharper effort estimate");
        assertEquals(ProjectStatus.REWORK_REQUIRED, service.get(id).getStatus());

        service.resubmitForReview(id);
        assertEquals(ProjectStatus.UNDER_REVIEW, service.get(id).getStatus());
    }
}
