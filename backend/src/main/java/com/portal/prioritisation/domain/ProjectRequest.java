package com.portal.prioritisation.domain;

import com.portal.prioritisation.exception.ProjectLifecycleException;
import com.portal.prioritisation.exception.ProjectValidationException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Aggregate root of the portal: one project request and everything that happens to it.
 *
 * <p>This is starter code. It works for the first two workflow steps, but it is not
 * finished and it is not all well designed. Read the README before changing it.
 */
public class ProjectRequest {

    // ---- stable request data ------------------------------------------------------------
    private final UUID id;
    private final String requesterName;
    private final BusinessUnit businessUnit;
    private final String department;
    private final RequiredFor requiredFor;
    private final RequestType requestType;
    private final String requirementsSummary;
    private final LocalDate requiredBy;
    private final Sponsor sponsor;
    private final Set<BenefitType> benefits;
    private final Instant createdAt;

    // ---- lifecycle state ----------------------------------------------------------------
    private ProjectStatus status = ProjectStatus.DRAFT;
    private Instant submittedAt;
    private RequirementsAssessment assessment;
    private ScoreCard scoreCard;
    private final List<ApprovalDecision> decisions = new ArrayList<>();
    private String pickedBy;
    private Instant pickedAt;
    private RequirementsDocumentRef requirementsDocument;
    private final List<ProjectTask> tasks = new ArrayList<>();
    private Instant completedAt;
    private ProjectFeedback feedback;
    private final List<StatusChange> history = new ArrayList<>();

    private ProjectRequest(Builder b, Instant now) {
        this.id = UUID.randomUUID();
        this.requesterName = b.requesterName.strip();
        this.businessUnit = b.businessUnit;
        this.department = b.department.strip();
        this.requiredFor = b.requiredFor;
        this.requestType = b.requestType;
        this.requirementsSummary = b.requirementsSummary.strip();
        this.requiredBy = b.requiredBy;
        this.sponsor = b.sponsor;
        this.benefits = Set.copyOf(b.benefits);
        this.createdAt = now;
        this.history.add(new StatusChange(null, ProjectStatus.DRAFT, "create", now));
    }

    public static Builder builder() {
        return new Builder(Clock.system(ZoneId.of("Asia/Kolkata")));
    }

    public static Builder builder(Clock clock) {
        return new Builder(clock);
    }

    // =====================================================================================
    // State changes
    // =====================================================================================

    public void submit(Instant at) {
        requireStatus("submit", ProjectStatus.DRAFT);
        this.submittedAt = at;
        transitionTo(ProjectStatus.SUBMITTED, "submit", at);
    }

    public void startReview(Instant at) {
        requireStatus("startReview", ProjectStatus.SUBMITTED);
        transitionTo(ProjectStatus.UNDER_REVIEW, "startReview", at);
    }

    public void recordAssessment(RequirementsAssessment newAssessment, Instant at) {
        requireStatus("recordAssessment", ProjectStatus.UNDER_REVIEW);
        if (newAssessment == null) {
            throw new ProjectValidationException("RequirementsAssessment", "assessment is required");
        }
        Instant timestamp = Objects.requireNonNull(at, "at");
        this.assessment = newAssessment;
        history.add(new StatusChange(status, status, "recordAssessment", timestamp));
    }

    public void requireScorable() {
        requireStatus("score", ProjectStatus.UNDER_REVIEW);
        if (assessment == null) {
            throw new ProjectLifecycleException(id, status, "score",
                    "cannot score a request without a requirements assessment");
        }
    }

    public void score(ScoreCard newScoreCard, Instant at) {
        requireScorable();
        if (newScoreCard == null) {
            throw new ProjectValidationException("ScoreCard", "scoreCard is required");
        }
        this.scoreCard = newScoreCard;
        transitionTo(ProjectStatus.SCORED, "score", Objects.requireNonNull(at, "at"));
    }

    public void approve(String decidedBy, String comment, Instant at) {
        requireStatus("approve", ProjectStatus.SCORED);
        String actor = requireNonBlank("decidedBy", decidedBy, "ApprovalDecision");
        decisions.add(new ApprovalDecision(Decision.APPROVE, actor, comment, at));
        transitionTo(ProjectStatus.APPROVED, "approve", at);
    }

    public void reject(String decidedBy, String comment, Instant at) {
        requireStatus("reject", ProjectStatus.SCORED);
        List<String> violations = new ArrayList<>();
        if (decidedBy == null || decidedBy.isBlank()) {
            violations.add("decidedBy is required");
        }
        if (comment == null || comment.isBlank()) {
            violations.add("comment is required when rejecting a project");
        }
        if (!violations.isEmpty()) {
            throw new ProjectValidationException("ApprovalDecision", violations);
        }
        decisions.add(new ApprovalDecision(Decision.REJECT, decidedBy.trim(), comment.trim(), at));
        transitionTo(ProjectStatus.REJECTED, "reject", at);
    }

    public void requestRework(String decidedBy, String comment, Instant at) {
        requireStatus("requestRework", ProjectStatus.SCORED);
        List<String> violations = new ArrayList<>();
        if (decidedBy == null || decidedBy.isBlank()) {
            violations.add("decidedBy is required");
        }
        if (comment == null || comment.isBlank()) {
            violations.add("comment is required when requesting rework");
        }
        if (!violations.isEmpty()) {
            throw new ProjectValidationException("ApprovalDecision", violations);
        }
        decisions.add(new ApprovalDecision(Decision.REWORK, decidedBy.trim(), comment.trim(), at));
        transitionTo(ProjectStatus.REWORK_REQUIRED, "requestRework", at);
    }

    public void resubmitForReview(Instant at) {
        requireStatus("resubmitForReview", ProjectStatus.REWORK_REQUIRED);
        transitionTo(ProjectStatus.UNDER_REVIEW, "resubmitForReview", at);
    }

    public void pickForBacklog(String pickedBy, Instant at) {
        requireStatus("pickForBacklog", ProjectStatus.APPROVED);
        String actor = requireNonBlank("pickedBy", pickedBy, "ProjectRequest");
        this.pickedBy = actor;
        this.pickedAt = at;
        transitionTo(ProjectStatus.PICKED, "pickForBacklog", at);
    }

    public void attachRequirementsDocument(RequirementsDocumentRef document, Instant at) {
        requireStatus("attachRequirementsDocument", ProjectStatus.PICKED);
        if (document == null) {
            throw new ProjectValidationException("RequirementsDocumentRef", "document is required");
        }
        this.requirementsDocument = document;
        transitionTo(ProjectStatus.READY_FOR_EXECUTION, "attachRequirementsDocument", at);
    }

    public void addTask(ProjectTask task) {
        requireStatus("addTask", ProjectStatus.PICKED, ProjectStatus.READY_FOR_EXECUTION, ProjectStatus.IN_PROGRESS);
        if (task == null) {
            throw new ProjectValidationException("ProjectTask", "task is required");
        }
        boolean duplicate = tasks.stream().anyMatch(existing -> existing.getId().equals(task.getId()));
        if (duplicate) {
            throw new ProjectValidationException("ProjectTask", "task already exists: " + task.getId());
        }
        tasks.add(task);
    }

    public void updateTaskStatus(UUID taskId, TaskStatus newStatus, Instant at) {
        requireStatus("updateTaskStatus", ProjectStatus.IN_PROGRESS);
        if (taskId == null) {
            throw new ProjectValidationException("ProjectTask", "taskId is required");
        }
        if (newStatus == null) {
            throw new ProjectValidationException("ProjectTask", "status is required");
        }
        ProjectTask task = tasks.stream()
                .filter(t -> t.getId().equals(taskId))
                .findFirst()
                .orElseThrow(() -> new ProjectValidationException("ProjectTask", "task not found: " + taskId));
        if (!task.canTransitionTo(newStatus)) {
            throw new ProjectLifecycleException(id, status, "updateTaskStatus",
                    "cannot transition task " + taskId + " from " + task.getStatus() + " to " + newStatus);
        }
        task.transitionTo(newStatus, at);
    }

    public void startExecution(Instant at) {
        requireStatus("startExecution", ProjectStatus.READY_FOR_EXECUTION);
        if (requirementsDocument == null) {
            throw new ProjectLifecycleException(id, status, "startExecution",
                    "requirements document must be attached before execution");
        }
        if (tasks.isEmpty()) {
            throw new ProjectLifecycleException(id, status, "startExecution",
                    "at least one task must exist before starting execution");
        }
        transitionTo(ProjectStatus.IN_PROGRESS, "startExecution", at);
    }

    public void completeProject(Instant at) {
        requireStatus("completeProject", ProjectStatus.IN_PROGRESS);
        if (tasks.isEmpty()) {
            throw new ProjectLifecycleException(id, status, "completeProject",
                    "cannot complete a project with no tasks");
        }
        BigDecimal progress = progressPercentage();
        if (progress.compareTo(new BigDecimal("100.00")) != 0) {
            throw new ProjectLifecycleException(id, status, "completeProject",
                    "all tasks must be DONE before completing (current progress: " + progress + "%)");
        }
        this.completedAt = at;
        transitionTo(ProjectStatus.COMPLETED, "completeProject", at);
    }

    public void recordFeedback(ProjectFeedback feedback) {
        requireStatus("recordFeedback", ProjectStatus.COMPLETED);
        if (feedback == null) {
            throw new ProjectValidationException("ProjectFeedback", "feedback is required");
        }
        this.feedback = feedback;
    }

    private void transitionTo(ProjectStatus newStatus, String operation, Instant at) {
        history.add(new StatusChange(status, newStatus, operation, at));
        this.status = newStatus;
    }

    private void requireStatus(String operation, ProjectStatus... allowed) {
        for (ProjectStatus candidate : allowed) {
            if (this.status == candidate) {
                return;
            }
        }
        throw new ProjectLifecycleException(id, status, operation,
                "allowed only when status is " + Arrays.toString(allowed));
    }

    private static String requireNonBlank(String field, String value, String subject) {
        if (value == null || value.isBlank()) {
            throw new ProjectValidationException(subject, field + " is required");
        }
        return value.trim();
    }

    // =====================================================================================
    // Derived state
    // =====================================================================================

    /** done / total x 100, two decimals. 0.00 when there are no tasks. */
    public BigDecimal progressPercentage() {
        if (tasks.isEmpty()) {
            return new BigDecimal("0.00");
        }
        long done = tasks.stream().filter(ProjectTask::isDone).count();
        return BigDecimal.valueOf(done)
                .multiply(new BigDecimal("100"))
                .divide(BigDecimal.valueOf(tasks.size()), 2, RoundingMode.HALF_UP);
    }

    public boolean isClosed() {
        return status.isTerminal();
    }

    /** Operations currently permitted by the workflow state machine. */
    public List<String> allowedActions() {
        return switch (status) {
            case DRAFT -> List.of("submit");
            case SUBMITTED -> List.of("startReview");
            case UNDER_REVIEW -> assessment == null
                    ? List.of("recordAssessment")
                    : List.of("recordAssessment", "score");
            case SCORED -> List.of("approve", "requestRework", "reject");
            case REWORK_REQUIRED -> List.of("resubmitForReview");
            case APPROVED -> List.of("pickForBacklog");
            case PICKED -> List.of("attachRequirementsDocument", "addTask");
            case READY_FOR_EXECUTION -> tasks.isEmpty()
                    ? List.of("addTask")
                    : List.of("addTask", "startExecution");
            case IN_PROGRESS -> progressPercentage().compareTo(new BigDecimal("100.00")) == 0
                    ? List.of("addTask", "updateTaskStatus", "completeProject")
                    : List.of("addTask", "updateTaskStatus");
            case COMPLETED -> List.of("recordFeedback");
            case REJECTED -> List.of();
        };
    }

    // =====================================================================================
    // Getters
    // =====================================================================================

    public UUID getId() { return id; }
    public String getRequesterName() { return requesterName; }
    public BusinessUnit getBusinessUnit() { return businessUnit; }
    public String getDepartment() { return department; }
    public RequiredFor getRequiredFor() { return requiredFor; }
    public RequestType getRequestType() { return requestType; }
    public String getRequirementsSummary() { return requirementsSummary; }
    public LocalDate getRequiredBy() { return requiredBy; }
    public Sponsor getSponsor() { return sponsor; }
    public Set<BenefitType> getBenefits() { return benefits; }
    public Instant getCreatedAt() { return createdAt; }
    public ProjectStatus getStatus() { return status; }
    public boolean isPicked() { return status == ProjectStatus.PICKED; }
    public Optional<Instant> getSubmittedAt() { return Optional.ofNullable(submittedAt); }
    public Optional<RequirementsAssessment> getAssessment() { return Optional.ofNullable(assessment); }
    public Optional<ScoreCard> getScoreCard() { return Optional.ofNullable(scoreCard); }
    public List<ApprovalDecision> getDecisions() { return Collections.unmodifiableList(decisions); }
    public Optional<String> getPickedBy() { return Optional.ofNullable(pickedBy); }
    public Optional<Instant> getPickedAt() { return Optional.ofNullable(pickedAt); }
    public Optional<RequirementsDocumentRef> getRequirementsDocument() { return Optional.ofNullable(requirementsDocument); }
    public List<ProjectTask> getTasks() { return Collections.unmodifiableList(tasks); }
    public Optional<Instant> getCompletedAt() { return Optional.ofNullable(completedAt); }
    public Optional<ProjectFeedback> getFeedback() { return Optional.ofNullable(feedback); }
    public List<StatusChange> getHistory() { return Collections.unmodifiableList(history); }

    // =====================================================================================
    // Builder
    // =====================================================================================

    public static final class Builder {

        private final Clock clock;
        private String requesterName;
        private BusinessUnit businessUnit;
        private String department;
        private RequiredFor requiredFor;
        private RequestType requestType;
        private String requirementsSummary;
        private LocalDate requiredBy;
        private Sponsor sponsor;
        private Set<BenefitType> benefits;

        private Builder(Clock clock) {
            this.clock = Objects.requireNonNull(clock, "clock");
        }

        public Builder requesterName(String requesterName) { this.requesterName = requesterName; return this; }
        public Builder businessUnit(BusinessUnit businessUnit) { this.businessUnit = businessUnit; return this; }
        public Builder department(String department) { this.department = department; return this; }
        public Builder requiredFor(RequiredFor requiredFor) { this.requiredFor = requiredFor; return this; }
        public Builder requestType(RequestType requestType) { this.requestType = requestType; return this; }
        public Builder requirementsSummary(String summary) { this.requirementsSummary = summary; return this; }
        public Builder requiredBy(LocalDate requiredBy) { this.requiredBy = requiredBy; return this; }
        public Builder requiredByEndOf(YearMonth month) {
            this.requiredBy = month == null ? null : month.atEndOfMonth();
            return this;
        }
        public Builder sponsor(Sponsor sponsor) { this.sponsor = sponsor; return this; }
        public Builder benefits(Set<BenefitType> benefits) { this.benefits = benefits; return this; }

        public ProjectRequest build() {
            List<String> violations = new ArrayList<>();
            if (requesterName == null || requesterName.isBlank()) {
                violations.add("requesterName is required");
            }
            if (businessUnit == null) {
                violations.add("businessUnit is required");
            }
            if (department == null || department.isBlank()) {
                violations.add("department is required");
            }
            if (requiredFor == null) {
                violations.add("requiredFor is required");
            }
            if (requestType == null) {
                violations.add("requestType is required");
            }
            if (requirementsSummary == null || requirementsSummary.isBlank()) {
                violations.add("requirementsSummary is required");
            } else if (wordCount(requirementsSummary) > 500) {
                violations.add("requirementsSummary must not exceed 500 words");
            }
            if (requiredBy == null) {
                violations.add("requiredBy is required");
            } else if (!requiredBy.isAfter(LocalDate.now(clock))) {
                violations.add("requiredBy must be a future date");
            }
            if (sponsor == null) {
                violations.add("sponsor is required");
            }
            if (benefits == null || benefits.isEmpty()) {
                violations.add("benefits must contain at least one benefit type");
            } else if (benefits.stream().anyMatch(Objects::isNull)) {
                violations.add("benefits must not contain null values");
            }
            if (!violations.isEmpty()) {
                throw new ProjectValidationException("ProjectRequest", violations);
            }
            return new ProjectRequest(this, clock.instant());
        }

        private static int wordCount(String text) {
            String trimmed = text.strip();
            return trimmed.isEmpty() ? 0 : trimmed.split("\\s+").length;
        }
    }
}
