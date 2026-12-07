package com.portal.prioritisation.domain;

import java.time.Instant;

/** One entry of the project's status timeline (audit trail of transitions). */
public record StatusChange(ProjectStatus from, ProjectStatus to, String operation, Instant at) {
}
