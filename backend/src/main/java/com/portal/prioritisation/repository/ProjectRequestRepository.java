package com.portal.prioritisation.repository;

import com.portal.prioritisation.domain.ProjectRequest;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ProjectRequestRepository {

    ProjectRequest save(ProjectRequest request);

    Optional<ProjectRequest> findById(UUID id);

    List<ProjectRequest> findAll();

    /**
     * APPROVED or PICKED projects ordered by: higher priority percentage, higher business impact,
     * earlier requiredBy, earlier submittedAt.
     */
    List<ProjectRequest> sortedBacklog();
}
