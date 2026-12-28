package com.portal.prioritisation.service;

import com.portal.prioritisation.domain.CriterionScores;
import com.portal.prioritisation.domain.ProjectEvent;
import com.portal.prioritisation.domain.ProjectEventType;
import com.portal.prioritisation.domain.ProjectFeedback;
import com.portal.prioritisation.domain.ProjectRequest;
import com.portal.prioritisation.domain.ProjectStatus;
import com.portal.prioritisation.domain.ProjectTask;
import com.portal.prioritisation.domain.RequirementsAssessment;
import com.portal.prioritisation.domain.RequirementsDocumentRef;
import com.portal.prioritisation.domain.ScoreCard;
import com.portal.prioritisation.domain.TaskStatus;
import com.portal.prioritisation.exception.ProjectNotFoundException;
import com.portal.prioritisation.exception.ProjectValidationException;
import com.portal.prioritisation.repository.ProjectRequestRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Use cases of the portal. The REST layer calls these methods, and so will our acceptance tests:
 * keep every public method signature in this class (see "Public contract" in the README).
 */
@Service
public class ProjectWorkflowService {

    private final ProjectRequestRepository repository;
    private final PriorityCalculator calculator;
    private final Clock clock;
    private final ApplicationEventPublisher eventPublisher;

    public ProjectWorkflowService(ProjectRequestRepository repository, PriorityCalculator calculator, Clock clock) {
        this(repository, calculator, clock, event -> {});
    }

    @Autowired
    public ProjectWorkflowService(ProjectRequestRepository repository,
                                  PriorityCalculator calculator,
                                  Clock clock,
                                  ApplicationEventPublisher eventPublisher) {
        this.repository = repository;
        this.calculator = calculator;
        this.clock = clock;
        this.eventPublisher = Objects.requireNonNull(eventPublisher, "eventPublisher");
    }

    public ProjectRequest register(ProjectRequest draft) {
        boolean isNew = repository.findById(draft.getId()).isEmpty();
        ProjectRequest saved = repository.save(draft);
        if (isNew) {
            publish(saved, ProjectEventType.CREATED, null, saved.getRequesterName(),
                    "Draft created for " + saved.getBusinessUnit() + " / " + saved.getDepartment(),
                    saved.getCreatedAt());
        }
        return saved;
    }

    public ProjectRequest get(UUID id) {
        return repository.findById(id).orElseThrow(() -> new ProjectNotFoundException(id));
    }

    public List<ProjectRequest> findAll() {
        return repository.findAll();
    }

    public List<ProjectRequest> sortedBacklog() {
        return repository.sortedBacklog();
    }

    // ---- implemented ----------------------------------------------------------------------

    public ProjectRequest submit(UUID id) {
        ProjectRequest request = get(id);
        ProjectStatus from = request.getStatus();
        Instant at = clock.instant();
        request.submit(at);
        ProjectRequest saved = repository.save(request);
        publish(saved, ProjectEventType.SUBMITTED, from, saved.getRequesterName(),
                "Project request submitted for review", at);
        return saved;
    }

    public ProjectRequest startReview(UUID id) {
        ProjectRequest request = get(id);
        ProjectStatus from = request.getStatus();
        Instant at = clock.instant();
        request.startReview(at);
        ProjectRequest saved = repository.save(request);
        publish(saved, ProjectEventType.REVIEW_STARTED, from, currentActor(),
                "Review started", at);
        return saved;
    }

    // ---- intake & prioritisation (student-1) ----------------------------------------------

    public ProjectRequest recordAssessment(UUID id, RequirementsAssessment assessment) {
        ProjectRequest request = get(id);
        ProjectStatus from = request.getStatus();
        Instant at = clock.instant();
        request.recordAssessment(assessment, at);
        ProjectRequest saved = repository.save(request);
        publish(saved, ProjectEventType.ASSESSED, from, assessment.evaluator(),
                "Feasibility " + assessment.feasibilityScore() + "/5, effort " + assessment.daysNeeded() + " days",
                at);
        return saved;
    }

    public ProjectRequest score(UUID id, CriterionScores scores, String evaluator) {
        ProjectRequest request = get(id);
        request.requireScorable();
        if (evaluator == null || evaluator.isBlank()) {
            throw new ProjectValidationException("ScoreCard", "evaluator is required");
        }
        ProjectStatus from = request.getStatus();
        Instant at = clock.instant();
        ScoreCard card = calculator.scoreCard(scores, evaluator.strip(), at);
        request.score(card, at);
        ProjectRequest saved = repository.save(request);
        publish(saved, ProjectEventType.SCORED, from, card.evaluator(),
                "Priority " + card.percentage() + "% (" + card.band() + ")", at);
        return saved;
    }

    // ---- workflow & delivery (student-2) --------------------------------------------------

    public ProjectRequest approve(UUID id, String decidedBy, String comment) {
        ProjectRequest request = get(id);
        ProjectStatus from = request.getStatus();
        Instant at = clock.instant();
        request.approve(decidedBy, comment, at);
        ProjectRequest saved = repository.save(request);
        publish(saved, ProjectEventType.APPROVED, from, decidedBy,
                comment == null || comment.isBlank() ? "Approved for backlog" : comment, at);
        return saved;
    }

    public ProjectRequest reject(UUID id, String decidedBy, String comment) {
        ProjectRequest request = get(id);
        ProjectStatus from = request.getStatus();
        Instant at = clock.instant();
        request.reject(decidedBy, comment, at);
        ProjectRequest saved = repository.save(request);
        publish(saved, ProjectEventType.REJECTED, from, decidedBy, comment, at);
        return saved;
    }

    public ProjectRequest requestRework(UUID id, String decidedBy, String comment) {
        ProjectRequest request = get(id);
        ProjectStatus from = request.getStatus();
        Instant at = clock.instant();
        request.requestRework(decidedBy, comment, at);
        ProjectRequest saved = repository.save(request);
        publish(saved, ProjectEventType.REWORK_REQUESTED, from, decidedBy, comment, at);
        return saved;
    }

    public ProjectRequest resubmitForReview(UUID id) {
        ProjectRequest request = get(id);
        ProjectStatus from = request.getStatus();
        Instant at = clock.instant();
        request.resubmitForReview(at);
        ProjectRequest saved = repository.save(request);
        publish(saved, ProjectEventType.RESUBMITTED, from, currentActor(),
                "Resubmitted for review after rework", at);
        return saved;
    }

    public ProjectRequest pickForBacklog(UUID id, String pickedBy) {
        ProjectRequest request = get(id);
        ProjectStatus from = request.getStatus();
        Instant at = clock.instant();
        request.pickForBacklog(pickedBy, at);
        ProjectRequest saved = repository.save(request);
        publish(saved, ProjectEventType.PICKED, from, pickedBy,
                "Picked from backlog", at);
        return saved;
    }

    public ProjectRequest attachRequirementsDocument(UUID id, RequirementsDocumentRef document) {
        ProjectRequest request = get(id);
        ProjectStatus from = request.getStatus();
        Instant at = clock.instant();
        request.attachRequirementsDocument(document, at);
        ProjectRequest saved = repository.save(request);
        publish(saved, ProjectEventType.DOCUMENT_ATTACHED, from, document.approvedBy(),
                "Attached BRD " + document.fileName() + " v" + document.version(), at);
        return saved;
    }

    public ProjectRequest addTask(UUID id, ProjectTask task) {
        ProjectRequest request = get(id);
        ProjectStatus from = request.getStatus();
        Instant at = clock.instant();
        request.addTask(task);
        ProjectRequest saved = repository.save(request);
        publish(saved, ProjectEventType.TASK_ADDED, from, currentActor(),
                "Added task '" + task.getTitle() + "' (" + task.getEstimatedDays() + " d)", at);
        return saved;
    }

    public ProjectRequest updateTaskStatus(UUID id, UUID taskId, TaskStatus status) {
        ProjectRequest request = get(id);
        ProjectStatus from = request.getStatus();
        Instant at = clock.instant();
        request.updateTaskStatus(taskId, status, at);
        String taskTitle = request.getTasks().stream()
                .filter(t -> t.getId().equals(taskId))
                .map(ProjectTask::getTitle)
                .findFirst()
                .orElse(taskId.toString());
        ProjectRequest saved = repository.save(request);
        publish(saved, ProjectEventType.TASK_UPDATED, from, currentActor(),
                "Task '" + taskTitle + "' -> " + status + " (" + saved.progressPercentage() + "%)", at);
        return saved;
    }

    public ProjectRequest startExecution(UUID id) {
        ProjectRequest request = get(id);
        ProjectStatus from = request.getStatus();
        Instant at = clock.instant();
        request.startExecution(at);
        ProjectRequest saved = repository.save(request);
        publish(saved, ProjectEventType.EXECUTION_STARTED, from, currentActor(),
                "Execution started with " + saved.getTasks().size() + " task(s)", at);
        return saved;
    }

    public ProjectRequest completeProject(UUID id) {
        ProjectRequest request = get(id);
        ProjectStatus from = request.getStatus();
        Instant at = clock.instant();
        request.completeProject(at);
        ProjectRequest saved = repository.save(request);
        publish(saved, ProjectEventType.COMPLETED, from, currentActor(),
                "Project completed at " + saved.progressPercentage() + "%", at);
        return saved;
    }

    public ProjectRequest recordFeedback(UUID id, ProjectFeedback feedback) {
        ProjectRequest request = get(id);
        ProjectStatus from = request.getStatus();
        Instant at = clock.instant();
        request.recordFeedback(feedback);
        ProjectRequest saved = repository.save(request);
        publish(saved, ProjectEventType.FEEDBACK_RECORDED, from, currentActor(),
                "Adoption " + feedback.adoptionPercentage() + "%, users " + feedback.numberOfUsers(), at);
        return saved;
    }

    private void publish(ProjectRequest project, ProjectEventType type, ProjectStatus from,
                         String actor, String details, Instant at) {
        eventPublisher.publishEvent(new ProjectEvent(
                UUID.randomUUID(),
                project.getId(),
                project.getRequirementsSummary(),
                type,
                from,
                project.getStatus(),
                actor,
                details,
                at));
    }

    private static String currentActor() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            return "system";
        }
        return auth.getName();
    }
}
