package com.portal.prioritisation.api;

import com.portal.prioritisation.domain.BenefitType;
import com.portal.prioritisation.domain.BusinessUnit;
import com.portal.prioritisation.domain.PriorityBand;
import com.portal.prioritisation.domain.ProjectEventType;
import com.portal.prioritisation.domain.ProjectStatus;
import com.portal.prioritisation.domain.RequestType;
import com.portal.prioritisation.domain.RequiredFor;
import com.portal.prioritisation.domain.SponsorType;
import com.portal.prioritisation.domain.TaskStatus;
import com.portal.prioritisation.service.PriorityCalculator;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/** Enum values and scoring weights for dropdowns, so the UI never hard-codes them. */
@RestController
@RequestMapping("/api/reference-data")
public class ReferenceDataController {

    private final PriorityCalculator calculator;

    public ReferenceDataController(PriorityCalculator calculator) {
        this.calculator = calculator;
    }

    @GetMapping
    public Map<String, Object> referenceData() {
        return Map.of(
                "businessUnits", names(BusinessUnit.values()),
                "requiredFor", names(RequiredFor.values()),
                "requestTypes", names(RequestType.values()),
                "benefitTypes", names(BenefitType.values()),
                "sponsorTypes", names(SponsorType.values()),
                "projectStatuses", names(ProjectStatus.values()),
                "taskStatuses", names(TaskStatus.values()),
                "priorityBands", names(PriorityBand.values()),
                "eventTypes", names(ProjectEventType.values()),
                "scoringWeights", calculator.getWeights());
    }

    private static List<String> names(Enum<?>[] values) {
        return Arrays.stream(values).map(Enum::name).toList();
    }
}
