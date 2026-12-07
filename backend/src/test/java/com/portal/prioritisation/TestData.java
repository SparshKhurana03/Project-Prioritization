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

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Set;

/** Valid sample data used across tests. */
public final class TestData {

    private TestData() {
    }

    public static ProjectRequest.Builder validBuilder(Clock clock) {
        return ProjectRequest.builder(clock)
                .requesterName("Asha Singh")
                .businessUnit(BusinessUnit.MOTOR)
                .department("Manufacturing Excellence")
                .requiredFor(RequiredFor.PLANT_OT)
                .requestType(RequestType.AUTOMATION)
                .requirementsSummary("Automate daily production-loss consolidation.")
                .requiredBy(LocalDate.now(clock).plusMonths(2))
                .sponsor(new Sponsor(SponsorType.DEPARTMENT_HOD, "Plant HOD"))
                .benefits(Set.of(BenefitType.TIME_SAVING, BenefitType.COST_SAVING));
    }

    public static RequirementsAssessment assessment(Clock clock) {
        return new RequirementsAssessment(
                "Feasible with existing MES data feed.",
                4,
                new BusinessValueEstimate(new BigDecimal("520"), new BigDecimal("150000")),
                20,
                new BigDecimal("80000.00"),
                "Ravi (IT-BA)",
                clock.instant());
    }

    public static CriterionScores scores(int... s) {
        return new CriterionScores(s[0], s[1], s[2], s[3], s[4], s[5]);
    }

    public static RequirementsDocumentRef brd(Clock clock) {
        return new RequirementsDocumentRef("BRD-001", "loss-consolidation-brd.docx",
                "sharepoint://brd/loss-consolidation-brd.docx", 1, "Plant HOD", clock.instant());
    }

    public static ProjectTask task(Clock clock, String title) {
        return ProjectTask.create(title, null, 3, LocalDate.now(clock).plusDays(14));
    }
}
