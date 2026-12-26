package com.portal.prioritisation.api;

import com.portal.prioritisation.exception.ProjectLifecycleException;
import com.portal.prioritisation.exception.ProjectNotFoundException;
import com.portal.prioritisation.exception.ProjectValidationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.List;

/**
 * Maps domain exceptions to RFC 7807 problem responses: 400 validation (with "violations"), 404 not found.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ProjectValidationException.class)
    public ProblemDetail validation(ProjectValidationException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        pd.setTitle("Validation failed");
        pd.setProperty("violations", ex.getViolations());
        return pd;
    }

    @ExceptionHandler(ProjectLifecycleException.class)
    public ProblemDetail lifecycle(ProjectLifecycleException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        pd.setTitle("Invalid lifecycle transition");
        pd.setProperty("projectId", ex.getProjectId());
        pd.setProperty("currentStatus", ex.getCurrentStatus());
        pd.setProperty("operation", ex.getOperation());
        return pd;
    }

    /** Starter only: lets the UI show which use cases are still unimplemented. */
    @ExceptionHandler(UnsupportedOperationException.class)
    public ProblemDetail notImplemented(UnsupportedOperationException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_IMPLEMENTED, ex.getMessage());
        pd.setTitle("Not implemented yet");
        return pd;
    }

    @ExceptionHandler(ProjectNotFoundException.class)
    public ProblemDetail notFound(ProjectNotFoundException ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        pd.setTitle("Not found");
        return pd;
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MethodArgumentTypeMismatchException.class})
    public ProblemDetail unreadable(Exception ex) {
        ProblemDetail pd = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "The request body or a parameter could not be read. Check field types and enum values.");
        pd.setTitle("Malformed request");
        pd.setProperty("violations", List.of(rootMessage(ex)));
        return pd;
    }

    private static String rootMessage(Throwable ex) {
        Throwable t = ex;
        while (t.getCause() != null && t.getCause() != t) {
            t = t.getCause();
        }
        String msg = t.getMessage() == null ? t.getClass().getSimpleName() : t.getMessage();
        return msg.length() > 300 ? msg.substring(0, 300) : msg;
    }
}
