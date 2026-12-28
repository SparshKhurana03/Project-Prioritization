package com.portal.prioritisation.api;

import com.portal.prioritisation.api.dto.ProjectResponse;
import com.portal.prioritisation.api.dto.ProjectSummary;
import com.portal.prioritisation.api.dto.Requests;
import com.portal.prioritisation.domain.BusinessValueEstimate;
import com.portal.prioritisation.domain.CriterionScores;
import com.portal.prioritisation.domain.ProjectFeedback;
import com.portal.prioritisation.domain.ProjectRequest;
import com.portal.prioritisation.domain.ProjectStatus;
import com.portal.prioritisation.domain.ProjectTask;
import com.portal.prioritisation.domain.RequirementsAssessment;
import com.portal.prioritisation.domain.RequirementsDocumentRef;
import com.portal.prioritisation.domain.Sponsor;
import com.portal.prioritisation.exception.ProjectValidationException;
import com.portal.prioritisation.service.ProjectWorkflowService;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Thin HTTP adapter: translate JSON into domain values, call the workflow service, map back.
 * No business rule is decided here.
 */
@RestController
@RequestMapping("/api")
public class ProjectController {

    private final ProjectWorkflowService service;
    private final Clock clock;

    public ProjectController(ProjectWorkflowService service, Clock clock) {
        this.service = service;
        this.clock = clock;
    }

    // ---- queries ------------------------------------------------------------------------

    @GetMapping("/projects")
    public List<ProjectSummary> list(@RequestParam(required = false) ProjectStatus status) {
        return service.findAll().stream()
                .filter(p -> status == null || p.getStatus() == status)
                .map(ProjectSummary::from)
                .toList();
    }

    @GetMapping("/projects/{id}")
    public ProjectResponse get(@PathVariable UUID id) {
        return ProjectResponse.from(service.get(id));
    }

    @GetMapping("/backlog")
    public List<ProjectSummary> backlog() {
        return service.sortedBacklog().stream().map(ProjectSummary::from).toList();
    }

    // ---- intake -------------------------------------------------------------------------

    @PostMapping("/projects")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('REQUESTER')")
    public ProjectResponse create(@RequestBody Requests.CreateProject body) {
        List<String> sponsorViolations = new ArrayList<>();
        Sponsor sponsor = null;
        if (body.sponsorType() != null || body.sponsorName() != null) {
            try {
                sponsor = new Sponsor(body.sponsorType(), body.sponsorName());
            } catch (ProjectValidationException ex) {
                sponsorViolations.addAll(ex.getViolations());
            }
        }
        try {
            ProjectRequest draft = ProjectRequest.builder(clock)
                    .requesterName(body.requesterName())
                    .businessUnit(body.businessUnit())
                    .department(body.department())
                    .requiredFor(body.requiredFor())
                    .requestType(body.requestType())
                    .requirementsSummary(body.requirementsSummary())
                    .requiredBy(body.requiredBy())
                    .sponsor(sponsor)
                    .benefits(body.benefits())
                    .build();
            return ProjectResponse.from(service.register(draft));
        } catch (ProjectValidationException ex) {
            if (sponsorViolations.isEmpty()) {
                throw ex;
            }
            List<String> combined = new ArrayList<>();
            for (String v : ex.getViolations()) {
                if (!"sponsor is required".equals(v)) {
                    combined.add(v);
                }
            }
            combined.addAll(sponsorViolations);
            throw new ProjectValidationException("ProjectRequest", combined);
        }
    }

    @PostMapping("/projects/{id}/submit")
    @PreAuthorize("hasRole('REQUESTER')")
    public ProjectResponse submit(@PathVariable UUID id) {
        return ProjectResponse.from(service.submit(id));
    }

    // ---- review, scoring, decision -------------------------------------------------------

    @PostMapping("/projects/{id}/start-review")
    @PreAuthorize("hasRole('EVALUATOR')")
    public ProjectResponse startReview(@PathVariable UUID id) {
        return ProjectResponse.from(service.startReview(id));
    }

    @PostMapping("/projects/{id}/assessment")
    @PreAuthorize("hasRole('EVALUATOR')")
    public ProjectResponse recordAssessment(@PathVariable UUID id, @RequestBody Requests.Assessment body) {
        RequirementsAssessment assessment = new RequirementsAssessment(
                body.summary(),
                body.feasibilityScore(),
                new BusinessValueEstimate(body.annualHoursSaved(), body.annualCostSavedInr()),
                body.daysNeeded(),
                body.costOfImplementation(),
                body.evaluator(),
                clock.instant());
        return ProjectResponse.from(service.recordAssessment(id, assessment));
    }

    @PostMapping("/projects/{id}/score")
    @PreAuthorize("hasRole('EVALUATOR')")
    public ProjectResponse score(@PathVariable UUID id, @RequestBody Requests.Score body) {
        CriterionScores scores = new CriterionScores(body.businessImpact(), body.strategicAlignment(),
                body.urgencyCompliance(), body.dataReadiness(), body.feasibilitySkills(), body.reuseScale());
        return ProjectResponse.from(service.score(id, scores, body.evaluator()));
    }

    @PostMapping("/projects/{id}/approve")
    @PreAuthorize("hasRole('HOD')")
    public ProjectResponse approve(@PathVariable UUID id, @RequestBody Requests.DecisionBody body) {
        return ProjectResponse.from(service.approve(id, body.decidedBy(), body.comment()));
    }

    @PostMapping("/projects/{id}/reject")
    @PreAuthorize("hasRole('HOD')")
    public ProjectResponse reject(@PathVariable UUID id, @RequestBody Requests.DecisionBody body) {
        return ProjectResponse.from(service.reject(id, body.decidedBy(), body.comment()));
    }

    @PostMapping("/projects/{id}/rework")
    @PreAuthorize("hasRole('HOD')")
    public ProjectResponse requestRework(@PathVariable UUID id, @RequestBody Requests.DecisionBody body) {
        return ProjectResponse.from(service.requestRework(id, body.decidedBy(), body.comment()));
    }

    @PostMapping("/projects/{id}/resubmit")
    @PreAuthorize("hasRole('EVALUATOR')")
    public ProjectResponse resubmit(@PathVariable UUID id) {
        return ProjectResponse.from(service.resubmitForReview(id));
    }

    // ---- backlog and execution -----------------------------------------------------------

    @PostMapping("/projects/{id}/pick")
    @PreAuthorize("hasRole('IT_BA_LEAD')")
    public ProjectResponse pick(@PathVariable UUID id, @RequestBody Requests.Pick body) {
        return ProjectResponse.from(service.pickForBacklog(id, body.pickedBy()));
    }

    @PostMapping("/projects/{id}/requirements-document")
    @PreAuthorize("hasRole('IT_BA_LEAD')")
    public ProjectResponse attachDocument(@PathVariable UUID id, @RequestBody Requests.RequirementsDocument body) {
        RequirementsDocumentRef doc = new RequirementsDocumentRef(body.documentId(), body.fileName(),
                body.location(), body.version(), body.approvedBy(), clock.instant());
        return ProjectResponse.from(service.attachRequirementsDocument(id, doc));
    }

    @PostMapping("/projects/{id}/tasks")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('IT_BA_LEAD')")
    public ProjectResponse addTask(@PathVariable UUID id, @RequestBody Requests.NewTask body) {
        ProjectTask task = ProjectTask.create(body.title(), body.details(), body.estimatedDays(), body.dueDate());
        return ProjectResponse.from(service.addTask(id, task));
    }

    @PatchMapping("/projects/{id}/tasks/{taskId}")
    @PreAuthorize("hasRole('IT_BA_LEAD')")
    public ProjectResponse updateTask(@PathVariable UUID id, @PathVariable UUID taskId,
                                      @RequestBody Requests.TaskStatusChange body) {
        return ProjectResponse.from(service.updateTaskStatus(id, taskId, body.status()));
    }

    @PostMapping("/projects/{id}/start-execution")
    @PreAuthorize("hasRole('IT_BA_LEAD')")
    public ProjectResponse startExecution(@PathVariable UUID id) {
        return ProjectResponse.from(service.startExecution(id));
    }

    @PostMapping("/projects/{id}/complete")
    @PreAuthorize("hasRole('IT_BA_LEAD')")
    public ProjectResponse complete(@PathVariable UUID id) {
        return ProjectResponse.from(service.completeProject(id));
    }

    @PostMapping("/projects/{id}/feedback")
    @PreAuthorize("hasRole('REQUESTER')")
    public ProjectResponse feedback(@PathVariable UUID id, @RequestBody Requests.Feedback body) {
        ProjectFeedback feedback = new ProjectFeedback(body.actualTimeSavedHours(), body.actualCostSavedInr(),
                body.comment(), body.numberOfUsers(), body.adoptionPercentage(), clock.instant());
        return ProjectResponse.from(service.recordFeedback(id, feedback));
    }
}
