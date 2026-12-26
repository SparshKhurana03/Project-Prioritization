package com.portal.prioritisation.repository;

import com.portal.prioritisation.domain.ProjectRequest;
import com.portal.prioritisation.domain.ProjectStatus;
import com.portal.prioritisation.domain.ScoreCard;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Repository
public class InMemoryProjectRequestRepository implements ProjectRequestRepository {

    private static final Comparator<ProjectRequest> BACKLOG_ORDER = Comparator
            .comparing(
                    (ProjectRequest r) -> r.getScoreCard().map(ScoreCard::percentage).orElse(null),
                    Comparator.nullsLast(Comparator.<BigDecimal>reverseOrder()))
            .thenComparing(
                    r -> r.getScoreCard().map(sc -> sc.scores().businessImpact()).orElse(null),
                    Comparator.nullsLast(Comparator.reverseOrder()))
            .thenComparing(
                    ProjectRequest::getRequiredBy,
                    Comparator.nullsLast(Comparator.<LocalDate>naturalOrder()))
            .thenComparing(
                    r -> r.getSubmittedAt().orElse(null),
                    Comparator.nullsLast(Comparator.<Instant>naturalOrder()))
            .thenComparing(ProjectRequest::getId);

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
        return List.copyOf(store.values());
    }

    @Override
    public List<ProjectRequest> sortedBacklog() {
        return store.values().stream()
                .filter(r -> r.getStatus() == ProjectStatus.APPROVED || r.getStatus() == ProjectStatus.PICKED)
                .sorted(BACKLOG_ORDER)
                .toList();
    }
}
