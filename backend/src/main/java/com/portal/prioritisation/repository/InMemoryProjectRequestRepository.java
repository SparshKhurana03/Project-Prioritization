package com.portal.prioritisation.repository;

import com.portal.prioritisation.domain.ProjectRequest;
import com.portal.prioritisation.domain.ProjectStatus;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Repository
public class InMemoryProjectRequestRepository implements ProjectRequestRepository {

    private final Map<UUID, ProjectRequest> store = new HashMap<>();

    @Override
    public ProjectRequest save(ProjectRequest request) {
        store.put(request.getId(), request);
        return request;
    }

    @Override
    public Optional<ProjectRequest> findById(UUID id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<ProjectRequest> findAll() {
        return new ArrayList<>(store.values());
    }

    @Override
    public List<ProjectRequest> sortedBacklog() {
        // TODO(candidate): apply the ordering present in the brief.
        return store.values().stream()
                .filter(r -> r.getStatus() == ProjectStatus.APPROVED)
                .toList();
    }
}
