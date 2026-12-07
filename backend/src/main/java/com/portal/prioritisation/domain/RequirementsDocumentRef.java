package com.portal.prioritisation.domain;

import java.time.Instant;

/**
 * Metadata of the formal requirements document (BRD). Storage is out of scope.
 *
 * TODO(candidate): validation logic: file name must end in .docx or .pdf,
 *  version positive, ids and names non-blank.
 */
public record RequirementsDocumentRef(
        String documentId,
        String fileName,
        String location,
        int version,
        String approvedBy,
        Instant approvedAt) {
}
