package com.portal.prioritisation.service;

import com.portal.prioritisation.MutableClock;
import com.portal.prioritisation.domain.BusinessValueEstimate;
import com.portal.prioritisation.domain.CriterionScores;
import com.portal.prioritisation.domain.PriorityBand;
import com.portal.prioritisation.domain.ProjectFeedback;
import com.portal.prioritisation.domain.ProjectRequest;
import com.portal.prioritisation.domain.ProjectStatus;
import com.portal.prioritisation.domain.ProjectTask;
import com.portal.prioritisation.domain.RequirementsAssessment;
import com.portal.prioritisation.domain.ScoreCard;
import com.portal.prioritisation.domain.TaskStatus;
import com.portal.prioritisation.exception.ProjectLifecycleException;
import com.portal.prioritisation.exception.ProjectValidationException;
import com.portal.prioritisation.repository.InMemoryProjectRequestRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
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
 * Workflow tests covering all 14 minimum scenarios from section 11 of the brief.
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

    private UUID scoredProject(CriterionScores criterionScores, LocalDate requiredBy) {
        ProjectRequest request = validBuilder(clock).requiredBy(requiredBy).build();
        UUID id = service.register(request).getId();
        service.submit(id);
        service.startReview(id);
        service.recordAssessment(id, assessment(clock));
        service.score(id, criterionScores, "Ravi (IT-BA)");
        return id;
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
        UUID id = scoredProject(scores(5, 4, 4, 3, 4, 5), LocalDate.now(clock).plusMonths(2));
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
        UUID id = scoredProject(scores(5, 4, 4, 3, 4, 5), LocalDate.now(clock).plusMonths(2));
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
        UUID id = scoredProject(scores(5, 4, 4, 3, 4, 5), LocalDate.now(clock).plusMonths(2));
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
        UUID id = scoredProject(scores(5, 4, 4, 3, 4, 5), LocalDate.now(clock).plusMonths(2));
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
        UUID id = scoredProject(scores(5, 4, 4, 3, 4, 5), LocalDate.now(clock).plusMonths(2));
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

        // 5,4,3,3,3,3 -> (125+80+45+45+45+30)/5 = 74.00%
        UUID lowScore = scoredProject(scores(5, 4, 3, 3, 3, 3), earlier);
        clock.advance(Duration.ofMinutes(5));
        // 4,5,4,3,4,5 -> (100+100+60+45+60+50)/5 = 83.00% (or tie with 4,5,4,4,3,5 = 84.00%!)
        UUID highScoreLowImpact = scoredProject(scores(4, 5, 4, 4, 3, 5), earlier);
        clock.advance(Duration.ofMinutes(5));
        UUID highScoreLaterDate = scoredProject(scores(5, 4, 4, 3, 4, 5), later);
        clock.advance(Duration.ofMinutes(5));
        UUID highScoreLaterSubmit = scoredProject(scores(5, 4, 4, 3, 4, 5), earlier);

        // Earlier-submitted project that ties score (84.00), impact (5), and requiredBy (earlier)
        MutableClock earlierClock = MutableClock.startingAt("2026-01-05T04:00:00Z");
        ProjectRequest earlierReq = validBuilder(earlierClock).requiredBy(earlier).build();
        UUID earlierId = service.register(earlierReq).getId();
        earlierReq.submit(earlierClock.instant());
        earlierReq.startReview(earlierClock.instant());
        earlierReq.recordAssessment(assessment(earlierClock), earlierClock.instant());
        ScoreCard earlierCard = new PriorityCalculator()
                .scoreCard(scores(5, 4, 4, 3, 4, 5), "Ravi (IT-BA)", earlierClock.instant());
        earlierReq.score(earlierCard, earlierClock.instant());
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
        UUID id = scoredProject(scores(3, 4, 3, 3, 4, 3), LocalDate.now(clock).plusMonths(2));
        assertThrows(ProjectValidationException.class, () -> service.requestRework(id, "Plant HOD", "  "));

        service.requestRework(id, "Plant HOD", "Need sharper effort estimate");
        assertEquals(ProjectStatus.REWORK_REQUIRED, service.get(id).getStatus());

        service.resubmitForReview(id);
        assertEquals(ProjectStatus.UNDER_REVIEW, service.get(id).getStatus());
    }
}
