package com.portal.prioritisation;

import com.portal.prioritisation.domain.BenefitType;
import com.portal.prioritisation.domain.BusinessUnit;
import com.portal.prioritisation.domain.BusinessValueEstimate;
import com.portal.prioritisation.domain.CriterionScores;
import com.portal.prioritisation.domain.ProjectRequest;
import com.portal.prioritisation.domain.ProjectTask;
import com.portal.prioritisation.domain.RequestType;
import com.portal.prioritisation.domain.RequiredFor;
import com.portal.prioritisation.domain.RequirementsAssessment;
import com.portal.prioritisation.domain.RequirementsDocumentRef;
import com.portal.prioritisation.domain.Sponsor;
import com.portal.prioritisation.domain.SponsorType;
import com.portal.prioritisation.domain.TaskStatus;
import com.portal.prioritisation.service.ProjectWorkflowService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

/**
 * Seeds projects on start-up so the UI has something to show. Disable with portal.seed-data=false.
 *
 * <p>TODO(candidate): once the workflow is implemented, set portal.demo.happy-path=true and make
 * happyPath() run end to end, printing the project id, each status change, the score and the progress.
 * Then seed the other projects in their intended stages (SCORED and APPROVED seeding currently
 * stops early because those use cases are not implemented).
 */
@Component
@ConditionalOnProperty(name = "portal.seed-data", havingValue = "true", matchIfMissing = true)
public class DemoRunner implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DemoRunner.class);

    private final ProjectWorkflowService service;
    private final Clock clock;
    private final boolean runHappyPath;

    public DemoRunner(ProjectWorkflowService service, Clock clock,
                      @Value("${portal.demo.happy-path:false}") boolean runHappyPath) {
        this.service = service;
        this.clock = clock;
        this.runHappyPath = runHappyPath;
    }

    @Override
    public void run(String... args) {
        if (runHappyPath) {
            happyPath();
        }
        seed("Vendor invoice OCR for corporate finance", BusinessUnit.DRIVELINE, RequestType.AI_ML_ANALYSIS,
                new CriterionScores(4, 5, 3, 4, 3, 5), Stage.APPROVED);
        seed("Harden HMI workstations on Line 3", BusinessUnit.SENSORS, RequestType.SECURITY_HARDENING,
                new CriterionScores(5, 4, 5, 4, 4, 3), Stage.APPROVED);
        seed("Rail depot spares dashboard", BusinessUnit.RAILWAYS, RequestType.NEW_APPLICATION,
                new CriterionScores(3, 3, 2, 3, 4, 2), Stage.SCORED);
        seed("Shift handover e-logbook", BusinessUnit.MOTOR, RequestType.NEW_APPLICATION,
                null, Stage.SUBMITTED);
        seed("Change request: add OEE to plant report", BusinessUnit.MOTOR, RequestType.CHANGE_REQUEST,
                null, Stage.DRAFT);
    }

    private void happyPath() {
        ProjectRequest draft = base("Automate daily production-loss consolidation.", BusinessUnit.MOTOR,
                RequestType.AUTOMATION).build();
        UUID id = service.register(draft).getId();
        log.info("[demo] created project {} -> {}", id, status(id));

        service.submit(id);
        log.info("[demo] submit -> {}", status(id));
        service.startReview(id);
        log.info("[demo] startReview -> {}", status(id));
        service.recordAssessment(id, assessment());
        service.score(id, new CriterionScores(5, 4, 4, 3, 4, 5), "Ravi (IT-BA)");
        var card = service.get(id).getScoreCard().orElseThrow();
        log.info("[demo] score -> {} ({}%, {})", status(id), card.percentage(), card.band());
        service.approve(id, "Plant HOD", "High value, approved");
        log.info("[demo] approve -> {}", status(id));
        service.pickForBacklog(id, "IT-BA Lead");
        log.info("[demo] pickForBacklog -> {}", status(id));
        service.addTask(id, ProjectTask.create("Build ingestion job", null, 5, LocalDate.now(clock).plusDays(10)));
        service.addTask(id, ProjectTask.create("Publish loss dashboard", null, 3, LocalDate.now(clock).plusDays(20)));
        service.attachRequirementsDocument(id, new RequirementsDocumentRef("BRD-001", "loss-consolidation-brd.docx",
                "sharepoint://brd/loss-consolidation-brd.docx", 1, "Plant HOD", clock.instant()));
        log.info("[demo] attachRequirementsDocument -> {}", status(id));
        service.startExecution(id);
        log.info("[demo] startExecution -> {}", status(id));
        for (ProjectTask t : service.get(id).getTasks()) {
            service.updateTaskStatus(id, t.getId(), TaskStatus.DONE);
            log.info("[demo] task '{}' DONE -> progress {}%", t.getTitle(), service.get(id).progressPercentage());
        }
        service.completeProject(id);
        log.info("[demo] completeProject -> {}", status(id));
    }

    private enum Stage { DRAFT, SUBMITTED, SCORED, APPROVED }

    private void seed(String summary, BusinessUnit bu, RequestType type, CriterionScores scores, Stage stage) {
        UUID id = service.register(base(summary, bu, type).build()).getId();
        if (stage == Stage.DRAFT) {
            return;
        }
        service.submit(id);
        if (stage == Stage.SUBMITTED || !runHappyPath) {
            return; // TODO(candidate): remove "|| !runHappyPath" once scoring and decisions work
        }
        service.startReview(id);
        service.recordAssessment(id, assessment());
        service.score(id, scores, "Ravi (IT-BA)");
        if (stage == Stage.APPROVED) {
            service.approve(id, "BU Head", "Approved for backlog");
        }
    }

    private ProjectRequest.Builder base(String summary, BusinessUnit bu, RequestType type) {
        return ProjectRequest.builder(clock)
                .requesterName("Asha Singh")
                .businessUnit(bu)
                .department("Manufacturing Excellence")
                .requiredFor(RequiredFor.PLANT_OT)
                .requestType(type)
                .requirementsSummary(summary)
                .requiredBy(LocalDate.now(clock).plusMonths(2))
                .sponsor(new Sponsor(SponsorType.DEPARTMENT_HOD, "Plant HOD"))
                .benefits(Set.of(BenefitType.TIME_SAVING, BenefitType.COST_SAVING));
    }

    private RequirementsAssessment assessment() {
        return new RequirementsAssessment("Feasible using existing data feeds.", 4,
                new BusinessValueEstimate(new BigDecimal("520"), new BigDecimal("150000")),
                20, new BigDecimal("80000.00"), "Ravi (IT-BA)", clock.instant());
    }

    private String status(UUID id) {
        return service.get(id).getStatus().name();
    }
}
