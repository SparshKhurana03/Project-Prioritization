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
import com.portal.prioritisation.exception.ProjectLifecycleException;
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

    // ---- TODO(candidate) ------------------------------------------------------------------

    public ProjectRequest approve(UUID id, String decidedBy, String comment) {
        throw new UnsupportedOperationException("TODO: approve");
    }

    public ProjectRequest reject(UUID id, String decidedBy, String comment) {
        throw new UnsupportedOperationException("TODO: reject");
    }

    public ProjectRequest requestRework(UUID id, String decidedBy, String comment) {
        throw new UnsupportedOperationException("TODO: requestRework");
    }

    public ProjectRequest resubmitForReview(UUID id) {
        throw new UnsupportedOperationException("TODO: resubmitForReview");
    }

    public ProjectRequest pickForBacklog(UUID id, String pickedBy) {
        throw new UnsupportedOperationException("TODO: pickForBacklog");
    }

    public ProjectRequest attachRequirementsDocument(UUID id, RequirementsDocumentRef document) {
        throw new UnsupportedOperationException("TODO: attachRequirementsDocument");
    }

    public ProjectRequest addTask(UUID id, ProjectTask task) {
        throw new UnsupportedOperationException("TODO: addTask");
    }

    public ProjectRequest updateTaskStatus(UUID id, UUID taskId, TaskStatus status) {
        throw new UnsupportedOperationException("TODO: updateTaskStatus");
    }

    public ProjectRequest startExecution(UUID id) {
        throw new UnsupportedOperationException("TODO: startExecution");
    }

    public ProjectRequest completeProject(UUID id) {
        throw new UnsupportedOperationException("TODO: completeProject");
    }

    public ProjectRequest recordFeedback(UUID id, ProjectFeedback feedback) {
        throw new UnsupportedOperationException("TODO: recordFeedback");
    }
}
