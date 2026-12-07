package com.portal.prioritisation.exception;

import java.util.UUID;

public class ProjectNotFoundException extends RuntimeException {

    public ProjectNotFoundException(UUID id) {
        super("Project " + id + " was not found");
    }
}
