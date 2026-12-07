package com.portal.prioritisation.domain;

import java.time.Instant;

/** An explicit human decision on a scored project. */
public record ApprovalDecision(Decision decision, String decidedBy, String comment, Instant decidedAt) {
}
