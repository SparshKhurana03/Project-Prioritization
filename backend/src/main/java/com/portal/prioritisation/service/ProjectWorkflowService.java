package com.portal.prioritisation.service;

import com.portal.prioritisation.domain.CriterionScores;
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
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.util.List;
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

    public ProjectWorkflowService(ProjectRequestRepository repository, PriorityCalculator calculator, Clock clock) {
        this.repository = repository;
        this.calculator = calculator;
        this.clock = clock;
    }

    public ProjectRequest register(ProjectRequest draft) {
        return repository.save(draft);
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
        request.submit(clock.instant());
        return repository.save(request);
    }

    public ProjectRequest startReview(UUID id) {
        ProjectRequest request = get(id);
        request.startReview(clock.instant());
        return repository.save(request);
    }

    // ---- intake & prioritisation (student-1) ----------------------------------------------

    public ProjectRequest recordAssessment(UUID id, RequirementsAssessment assessment) {
        ProjectRequest request = get(id);
        request.recordAssessment(assessment, clock.instant());
        return repository.save(request);
    }

    public ProjectRequest score(UUID id, CriterionScores scores, String evaluator) {
        ProjectRequest request = get(id);
        request.requireScorable();
        if (evaluator == null || evaluator.isBlank()) {
            throw new ProjectValidationException("ScoreCard", "evaluator is required");
        }
        ScoreCard card = calculator.scoreCard(scores, evaluator.strip(), clock.instant());
        request.score(card, clock.instant());
        return repository.save(request);
    }

    // ---- workflow & delivery (student-2) --------------------------------------------------
    public ProjectRequest approve(UUID id, String decidedBy, String comment) {
        ProjectRequest request = get(id);
        request.approve(decidedBy, comment, clock.instant());
        return repository.save(request);
    }

    public ProjectRequest reject(UUID id, String decidedBy, String comment) {
        ProjectRequest request = get(id);
        request.reject(decidedBy, comment, clock.instant());
        return repository.save(request);
    }

    public ProjectRequest requestRework(UUID id, String decidedBy, String comment) {
        ProjectRequest request = get(id);
        request.requestRework(decidedBy, comment, clock.instant());
        return repository.save(request);
    }

    public ProjectRequest resubmitForReview(UUID id) {
        ProjectRequest request = get(id);
        request.resubmitForReview(clock.instant());
        return repository.save(request);
    }

    public ProjectRequest pickForBacklog(UUID id, String pickedBy) {
        ProjectRequest request = get(id);
        request.pickForBacklog(pickedBy, clock.instant());
        return repository.save(request);
    }

    public ProjectRequest attachRequirementsDocument(UUID id, RequirementsDocumentRef document) {
        ProjectRequest request = get(id);
        request.attachRequirementsDocument(document, clock.instant());
        return repository.save(request);
    }

    public ProjectRequest addTask(UUID id, ProjectTask task) {
        ProjectRequest request = get(id);
        request.addTask(task);
        return repository.save(request);
    }

    public ProjectRequest updateTaskStatus(UUID id, UUID taskId, TaskStatus status) {
        ProjectRequest request = get(id);
        request.updateTaskStatus(taskId, status, clock.instant());
        return repository.save(request);
    }

    public ProjectRequest startExecution(UUID id) {
        ProjectRequest request = get(id);
        request.startExecution(clock.instant());
        return repository.save(request);
    }

    public ProjectRequest completeProject(UUID id) {
        ProjectRequest request = get(id);
        request.completeProject(clock.instant());
        return repository.save(request);
    }

    public ProjectRequest recordFeedback(UUID id, ProjectFeedback feedback) {
        ProjectRequest request = get(id);
        request.recordFeedback(feedback);
        return repository.save(request);
    }
}
