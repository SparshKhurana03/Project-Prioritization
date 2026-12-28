package com.portal.prioritisation.domain;

import com.portal.prioritisation.exception.ProjectValidationException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Student2DomainValidationTest {

    private static final Instant NOW = Instant.parse("2026-01-05T04:30:00Z");

    @Test
    void requirementsDocumentAcceptsDocxAndPdf() {
        RequirementsDocumentRef docx = new RequirementsDocumentRef(
                "BRD-1", "scope.docx", "sharepoint://brd/scope.docx", 1, "HOD", NOW);
        RequirementsDocumentRef pdf = new RequirementsDocumentRef(
                "BRD-2", "scope.PDF", "sharepoint://brd/scope.pdf", 2, "HOD", NOW);

        assertEquals("BRD-1", docx.documentId());
        assertEquals(2, pdf.version());
    }

    @Test
    void requirementsDocumentCollectsAllViolations() {
        ProjectValidationException ex = assertThrows(ProjectValidationException.class,
                () -> new RequirementsDocumentRef(" ", "notes.txt", "", 0, null, null));

        assertEquals(6, ex.getViolations().size());
        assertThrows(ProjectValidationException.class,
                () -> new RequirementsDocumentRef("BRD-3", ".docx", "sharepoint://brd/empty", 1, "HOD", NOW));
        assertThrows(ProjectValidationException.class,
                () -> new RequirementsDocumentRef("BRD-4", ".pdf", "sharepoint://brd/empty", 1, "HOD", NOW));
    }

    @Test
    void taskValidationAllowsNullDetailsAndRejectsInvalidFields() {
        ProjectTask valid = ProjectTask.create("Extract feed", null, 3, LocalDate.of(2026, 2, 1));
        assertNull(valid.getDetails());
        assertEquals(TaskStatus.TODO, valid.getStatus());

        ProjectValidationException ex = assertThrows(ProjectValidationException.class,
                () -> ProjectTask.create(" ", "desc", 0, null));
        assertEquals(3, ex.getViolations().size());
    }

    @Test
    void taskTransitionsBlockReopeningDoneOrMovingBackToTodo() {
        ProjectTask task = ProjectTask.create("Dashboard", "Build view", 2, LocalDate.of(2026, 2, 1));
        assertTrue(task.canTransitionTo(TaskStatus.IN_PROGRESS));
        task.transitionTo(TaskStatus.IN_PROGRESS, NOW);
        assertFalse(task.canTransitionTo(TaskStatus.TODO));
        assertTrue(task.canTransitionTo(TaskStatus.DONE));
        task.transitionTo(TaskStatus.DONE, NOW);
        assertEquals(NOW, task.getCompletedAt());
        assertFalse(task.canTransitionTo(TaskStatus.IN_PROGRESS));
        assertTrue(task.canTransitionTo(TaskStatus.DONE));
    }

    @Test
    void feedbackRejectsNegativeValuesAndOutOfRangeAdoption() {
        ProjectFeedback valid = new ProjectFeedback(
                new BigDecimal("100"), BigDecimal.ZERO, "Good", 10, new BigDecimal("100.00"), NOW);
        assertEquals(10, valid.numberOfUsers());

        ProjectValidationException ex = assertThrows(ProjectValidationException.class,
                () -> new ProjectFeedback(new BigDecimal("-1"), new BigDecimal("-5"), "a".repeat(1001), -1,
                        new BigDecimal("100.01"), null));
        assertEquals(6, ex.getViolations().size());
        assertEquals(1000, new ProjectFeedback(
                BigDecimal.ZERO, BigDecimal.ZERO, "a".repeat(1000), 0, BigDecimal.ZERO, NOW).comment().length());
    }
}
