package com.portal.prioritisation.domain;

import com.portal.prioritisation.exception.ProjectValidationException;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Metadata of the formal requirements document (BRD). Storage is out of scope.
 */
public record RequirementsDocumentRef(
        String documentId,
        String fileName,
        String location,
        int version,
        String approvedBy,
        Instant approvedAt) {

    public RequirementsDocumentRef {
        List<String> violations = new ArrayList<>();
        if (documentId == null || documentId.isBlank()) {
            violations.add("documentId is required");
        }
        if (fileName == null || fileName.isBlank()) {
            violations.add("fileName is required");
        } else {
            String lower = fileName.trim().toLowerCase(Locale.ROOT);
            if (!lower.endsWith(".docx") && !lower.endsWith(".pdf")) {
                violations.add("fileName must end in .docx or .pdf");
            }
        }
        if (location == null || location.isBlank()) {
            violations.add("location is required");
        }
        if (version <= 0) {
            violations.add("version must be positive");
        }
        if (approvedBy == null || approvedBy.isBlank()) {
            violations.add("approvedBy is required");
        }
        if (approvedAt == null) {
            violations.add("approvedAt is required");
        }
        if (!violations.isEmpty()) {
            throw new ProjectValidationException("RequirementsDocumentRef", violations);
        }
    }
}
