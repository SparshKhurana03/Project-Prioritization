package com.portal.prioritisation.domain;

import com.portal.prioritisation.exception.ProjectValidationException;

/**
 * Sponsor of a request: a type plus display name. Directory lookup is out of scope.
 * This record is complete and shows one way to validate a value object.
 */
public record Sponsor(SponsorType type, String name) {

    public Sponsor {
        if (type == null) {
            throw new ProjectValidationException("Sponsor", "sponsor.type is required");
        }
        if (name == null || name.isBlank()) {
            throw new ProjectValidationException("Sponsor", "sponsor.name is required");
        }
        name = name.strip();
    }
}
