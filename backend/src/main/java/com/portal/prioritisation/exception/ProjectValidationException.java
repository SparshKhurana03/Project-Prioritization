package com.portal.prioritisation.exception;

import java.util.List;

/**
 * Thrown when input data breaks a domain rule. Carries every violation found,
 * so callers (and the UI) can show all problems at once instead of one per attempt.
 */
public class ProjectValidationException extends RuntimeException {

    private final List<String> violations;

    public ProjectValidationException(String subject, List<String> violations) {
        super(subject + " is invalid: " + String.join("; ", violations));
        this.violations = List.copyOf(violations);
    }

    public ProjectValidationException(String subject, String violation) {
        this(subject, List.of(violation));
    }

    public List<String> getViolations() {
        return violations;
    }
}
