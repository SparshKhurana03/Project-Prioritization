# REST API

Base path: `/api`. JSON in and out. Dates are ISO `yyyy-MM-dd`, timestamps are UTC instants.
Interactive docs: `http://localhost:8080/swagger-ui.html` when the backend is running.

Every workflow call returns the full updated project (`ProjectResponse`).

## Queries

| Method | Path | Returns |
|---|---|---|
| GET | `/projects?status={ProjectStatus}` | List of `ProjectSummary` (status filter optional) |
| GET | `/projects/{id}` | `ProjectResponse` |
| GET | `/backlog` | Ordered list of `ProjectSummary` (APPROVED and PICKED) |
| GET | `/reference-data` | Enum values and scoring weights for dropdowns |

## Workflow

| Method | Path | Body | Use case |
|---|---|---|---|
| POST | `/projects` | `{requesterName, businessUnit, department, requiredFor, requestType, requirementsSummary, requiredBy, sponsorType, sponsorName, benefits[]}` | Create a DRAFT (201) |
| POST | `/projects/{id}/submit` | — | DRAFT → SUBMITTED |
| POST | `/projects/{id}/start-review` | — | SUBMITTED → UNDER_REVIEW |
| POST | `/projects/{id}/assessment` | `{summary, feasibilityScore, annualHoursSaved, annualCostSavedInr, daysNeeded, costOfImplementation, evaluator}` | Record assessment (stays UNDER_REVIEW) |
| POST | `/projects/{id}/score` | `{businessImpact, strategicAlignment, urgencyCompliance, dataReadiness, feasibilitySkills, reuseScale, evaluator}` | UNDER_REVIEW → SCORED |
| POST | `/projects/{id}/approve` | `{decidedBy, comment}` | SCORED → APPROVED |
| POST | `/projects/{id}/reject` | `{decidedBy, comment}` | SCORED → REJECTED |
| POST | `/projects/{id}/rework` | `{decidedBy, comment}` | SCORED → REWORK_REQUIRED |
| POST | `/projects/{id}/resubmit` | — | REWORK_REQUIRED → UNDER_REVIEW |
| POST | `/projects/{id}/pick` | `{pickedBy}` | APPROVED → PICKED |
| POST | `/projects/{id}/requirements-document` | `{documentId, fileName, location, version, approvedBy}` | PICKED → READY_FOR_EXECUTION |
| POST | `/projects/{id}/tasks` | `{title, details, estimatedDays, dueDate}` | Add a task (201) |
| PATCH | `/projects/{id}/tasks/{taskId}` | `{status}` | Change a task's status |
| POST | `/projects/{id}/start-execution` | — | READY_FOR_EXECUTION → IN_PROGRESS |
| POST | `/projects/{id}/complete` | — | IN_PROGRESS → COMPLETED |
| POST | `/projects/{id}/feedback` | `{actualTimeSavedHours, actualCostSavedInr, comment, numberOfUsers, adoptionPercentage}` | Record feedback after completion |

## Errors

Errors use RFC 7807 problem details:

```json
{
  "status": 400,
  "title": "Validation failed",
  "detail": "ProjectRequest is invalid: ...",
  "violations": ["sponsor is required", "benefits must contain at least one benefit type"]
}
```

| Status | When |
|---|---|
| 400 | Invalid input (`violations` lists every problem) or unreadable JSON / unknown enum value |
| 404 | Unknown project id |
| 501 | Starter only: use case not implemented yet |
