package com.portal.prioritisation.service;

import com.portal.prioritisation.domain.ProjectEvent;
import com.portal.prioritisation.domain.ProjectEventType;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

/** In-memory audit log listening to published ProjectEvent domain events. */
@Service
public class ActivityLogService {

    private static final int DEFAULT_LIMIT = 50;
    private static final int MAX_LIMIT = 200;

    private final List<ProjectEvent> events = new CopyOnWriteArrayList<>();

    @EventListener
    public void onProjectEvent(ProjectEvent event) {
        if (event != null) {
            events.add(event);
        }
    }

    /** Most recent events across all projects (newest first). */
    public List<ProjectEvent> recent(Integer limit, ProjectEventType eventType) {
        int max = normalizeLimit(limit);
        List<ProjectEvent> result = new ArrayList<>();
        for (int i = events.size() - 1; i >= 0 && result.size() < max; i--) {
            ProjectEvent event = events.get(i);
            if (eventType == null || event.eventType() == eventType) {
                result.add(event);
            }
        }
        return Collections.unmodifiableList(result);
    }

    /** Full audit trail for one project (newest first). */
    public List<ProjectEvent> forProject(UUID projectId) {
        List<ProjectEvent> result = new ArrayList<>();
        for (int i = events.size() - 1; i >= 0; i--) {
            ProjectEvent event = events.get(i);
            if (event.projectId().equals(projectId)) {
                result.add(event);
            }
        }
        return Collections.unmodifiableList(result);
    }

    private static int normalizeLimit(Integer limit) {
        if (limit == null || limit <= 0) {
            return DEFAULT_LIMIT;
        }
        return Math.min(limit, MAX_LIMIT);
    }
}
