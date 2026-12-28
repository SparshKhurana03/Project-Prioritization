package com.portal.prioritisation.api;

import com.portal.prioritisation.domain.ProjectEvent;
import com.portal.prioritisation.domain.ProjectEventType;
import com.portal.prioritisation.service.ActivityLogService;
import com.portal.prioritisation.service.ProjectWorkflowService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

/** Read-only endpoints exposing domain events for the activity feed and per-project audit log. */
@RestController
@RequestMapping("/api")
public class ActivityController {

    private final ActivityLogService activityLog;
    private final ProjectWorkflowService workflowService;

    public ActivityController(ActivityLogService activityLog, ProjectWorkflowService workflowService) {
        this.activityLog = activityLog;
        this.workflowService = workflowService;
    }

    @GetMapping("/activity")
    public List<ProjectEvent> recent(@RequestParam(required = false) Integer limit,
                                     @RequestParam(required = false) ProjectEventType eventType) {
        return activityLog.recent(limit, eventType);
    }

    @GetMapping("/projects/{id}/activity")
    public List<ProjectEvent> forProject(@PathVariable UUID id) {
        // Ensure unknown project IDs return 404 instead of an empty list.
        workflowService.get(id);
        return activityLog.forProject(id);
    }
}
