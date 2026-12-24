package com.portal.prioritisation.domain;

import com.portal.prioritisation.exception.ProjectLifecycleException;
import com.portal.prioritisation.exception.ProjectValidationException;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.util.ArrayList;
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
    private boolean picked;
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

    public void setStatus(ProjectStatus newStatus) {
        history.add(new StatusChange(status, newStatus, newStatus.name(), Instant.now()));
        this.status = newStatus;
    }

    public void setPicked(boolean picked) {
        this.picked = picked;
    }

    public void submit(Instant at) {
        if (status != ProjectStatus.DRAFT) {
            throw new ProjectLifecycleException(id, status, "submit", "only a DRAFT can be submitted");
        }
        Instant timestamp = Objects.requireNonNull(at, "at");
        this.submittedAt = timestamp;
        history.add(new StatusChange(status, ProjectStatus.SUBMITTED, "submit", timestamp));
        this.status = ProjectStatus.SUBMITTED;
    }

    public void startReview(Instant at) {
        if (status != ProjectStatus.SUBMITTED) {
            throw new ProjectLifecycleException(id, status, "startReview", "only a SUBMITTED request can start review");
        }
        Instant timestamp = Objects.requireNonNull(at, "at");
        history.add(new StatusChange(status, ProjectStatus.UNDER_REVIEW, "startReview", timestamp));
        this.status = ProjectStatus.UNDER_REVIEW;
    }

    public void recordAssessment(RequirementsAssessment newAssessment, Instant at) {
        if (status != ProjectStatus.UNDER_REVIEW) {
            throw new ProjectLifecycleException(id, status, "recordAssessment",
                    "assessment can only be recorded when UNDER_REVIEW");
        }
        if (newAssessment == null) {
            throw new ProjectValidationException("RequirementsAssessment", "assessment is required");
        }
        Instant timestamp = Objects.requireNonNull(at, "at");
        this.assessment = newAssessment;
        history.add(new StatusChange(status, status, "recordAssessment", timestamp));
    }

    public void requireScorable() {
        if (status != ProjectStatus.UNDER_REVIEW) {
            throw new ProjectLifecycleException(id, status, "score", "only an UNDER_REVIEW request can be scored");
        }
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
        Instant timestamp = Objects.requireNonNull(at, "at");
        this.scoreCard = newScoreCard;
        history.add(new StatusChange(status, ProjectStatus.SCORED, "score", timestamp));
        this.status = ProjectStatus.SCORED;
    }

    // TODO(candidate): the remaining workflow operations (approve, reject, requestRework,
    //  resubmitForReview, pickForBacklog, attachRequirementsDocument, addTask,
    //  updateTaskStatus, startExecution, completeProject, recordFeedback) need somewhere to live.

    // =====================================================================================
    // Derived state
    // =====================================================================================

    /** done / total x 100, two decimals. 0.00 when there are no tasks. */
    public BigDecimal progressPercentage() {
        // TODO(candidate)
        return BigDecimal.ZERO;
    }

    public boolean isClosed() {
        // TODO(candidate)
        return false;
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
    public boolean isPicked() { return picked; }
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
