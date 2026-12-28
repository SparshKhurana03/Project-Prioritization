package com.portal.prioritisation.service;

import com.portal.prioritisation.MutableClock;
import com.portal.prioritisation.domain.ProjectEvent;
import com.portal.prioritisation.domain.ProjectEventType;
import com.portal.prioritisation.domain.ProjectFeedback;
import com.portal.prioritisation.domain.ProjectRequest;
import com.portal.prioritisation.domain.ProjectStatus;
import com.portal.prioritisation.domain.ProjectTask;
import com.portal.prioritisation.domain.TaskStatus;
import com.portal.prioritisation.exception.ProjectLifecycleException;
import com.portal.prioritisation.repository.InMemoryProjectRequestRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import java.util.UUID;

import static com.portal.prioritisation.TestData.assessment;
import static com.portal.prioritisation.TestData.brd;
import static com.portal.prioritisation.TestData.scores;
import static com.portal.prioritisation.TestData.task;
import static com.portal.prioritisation.TestData.validBuilder;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ActivityLogServiceTest {

    private MutableClock clock;
    private ActivityLogService activityLog;
    private ProjectWorkflowService service;

    @BeforeEach
    void setUp() {
        clock = MutableClock.startingAt("2026-01-05T04:30:00Z");
        activityLog = new ActivityLogService();
        ApplicationEventPublisher publisher = event -> {
            if (event instanceof ProjectEvent projectEvent) {
                activityLog.onProjectEvent(projectEvent);
            }
        };
        service = new ProjectWorkflowService(
                new InMemoryProjectRequestRepository(), new PriorityCalculator(), clock, publisher);
    }

    @Test
    void publishesAuditEventsAcrossCompleteHappyPath() {
        ProjectRequest draft = validBuilder(clock).build();
        UUID id = service.register(draft).getId();

        clock.advance(Duration.ofMinutes(10));
        service.submit(id);
        clock.advance(Duration.ofMinutes(10));
        service.startReview(id);
        service.recordAssessment(id, assessment(clock));
        service.score(id, scores(5, 4, 4, 3, 4, 5), "Ravi (IT-BA)");
        service.approve(id, "Plant HOD", "High ROI");
        service.pickForBacklog(id, "IT-BA Lead");
        ProjectTask t1 = task(clock, "Build ingestion job");
        service.addTask(id, t1);
        service.attachRequirementsDocument(id, brd(clock));
        service.startExecution(id);
        service.updateTaskStatus(id, t1.getId(), TaskStatus.DONE);
        service.completeProject(id);
        service.recordFeedback(id, new ProjectFeedback(
                new BigDecimal("480"), new BigDecimal("120000"), "Great", 15, new BigDecimal("90.00"), clock.instant()));

        List<ProjectEvent> projectEvents = activityLog.forProject(id);
        // Newest first
        assertEquals(ProjectEventType.FEEDBACK_RECORDED, projectEvents.get(0).eventType());
        assertEquals(ProjectEventType.COMPLETED, projectEvents.get(1).eventType());
        assertEquals(ProjectEventType.CREATED, projectEvents.get(projectEvents.size() - 1).eventType());
        assertEquals(13, projectEvents.size());

        List<ProjectEvent> approved = activityLog.recent(10, ProjectEventType.APPROVED);
        assertEquals(1, approved.size());
        assertEquals("Plant HOD", approved.get(0).actor());
        assertEquals(ProjectStatus.SCORED, approved.get(0).fromStatus());
        assertEquals(ProjectStatus.APPROVED, approved.get(0).toStatus());
        assertEquals("High ROI", approved.get(0).details());
    }

    @Test
    void failedTransitionsDoNotPublishEvents() {
        UUID id = service.register(validBuilder(clock).build()).getId();
        assertEquals(1, activityLog.forProject(id).size());

        assertThrows(ProjectLifecycleException.class, () -> service.startReview(id));
        assertThrows(ProjectLifecycleException.class, () -> service.approve(id, "Plant HOD", "Nope"));

        assertEquals(1, activityLog.forProject(id).size());
        assertEquals(ProjectEventType.CREATED, activityLog.forProject(id).get(0).eventType());
    }

    @Test
    void filtersByProjectLimitAndReturnsUnmodifiableLists() {
        UUID id1 = service.register(validBuilder(clock).build()).getId();
        UUID id2 = service.register(validBuilder(clock).build()).getId();
        service.submit(id2);

        assertEquals(1, activityLog.forProject(id1).size());
        assertEquals(2, activityLog.forProject(id2).size());
        assertEquals(2, activityLog.recent(2, null).size());
        assertTrue(activityLog.recent(10, ProjectEventType.APPROVED).isEmpty());
        assertThrows(UnsupportedOperationException.class, () -> activityLog.forProject(id1).clear());
        assertThrows(UnsupportedOperationException.class, () -> activityLog.recent(10, null).clear());
    }
}
