# Project Prioritisation Portal — Intern Exercise (starter code)

Employees send project ideas to the IT and Business Analytics team. The team reviews each request,
estimates its value and effort, scores it, records a decision, moves approved work into a backlog,
attaches a formal requirements document (BRD), tracks tasks and closes the project.

This repository is a **working but unfinished** full-stack application:

| Part | Stack | State |
|---|---|---|
| `backend/` | Java 17, Spring Boot 3, Maven, JUnit 5 | Runs. REST API is complete. Domain rules are partly implemented. |
| `frontend/` | React 18, Vite, React Router | Runs. Most screens exist. Some are missing; some need rework. |

Read the PDF brief (*Project Prioritisation Portal — Final Java 17 Intern Exercise*) alongside this file.

Where this README and the brief differ, this README wins (it adds the REST API and UI).

---

## 1. Getting started

**Prerequisites:** JDK 17 or newer, Maven 3.9+, Node.js 20+.

```bash
# Backend: http://localhost:8080  (OpenAPI UI at /swagger-ui.html)
cd backend
mvn spring-boot:run

# Backend tests
cd backend
mvn test

# Frontend: http://localhost:5173
cd frontend
npm install
npm run dev
```

The backend seeds a few demo projects on start-up (`portal.seed-data` in `application.yml`).
Data is in memory and resets on restart.

> All core backend domain rules, workflow transitions, tests, and frontend features are implemented.

## 2. How the code is organised

```
backend/src/main/java/com/portal/prioritisation
├── domain/       ProjectRequest (aggregate root + Builder), value objects, enums
├── service/      ProjectWorkflowService (use cases), PriorityCalculator, ScoringWeights
├── repository/   ProjectRequestRepository + in-memory implementation
├── exception/    ProjectValidationException, ProjectLifecycleException, ProjectNotFoundException
├── api/          REST controllers, request/response DTOs, GlobalExceptionHandler
├── config/       Clock (Asia/Kolkata), CORS
└── DemoRunner    start-up seeding / demo walk-through

frontend/src
├── api/          fetch client + one function per endpoint
├── pages/        Projects, New request, Project detail, Backlog
├── components/   badges, fields, error banner, workflow forms (components/workflow)
└── hooks/        reference data (enum values from the backend)
```

The REST endpoints are listed in [`docs/API.md`](docs/API.md).

## 3. Your tasks

### A. Backend — finish and improve the domain (most of the marks)

Implement every rule in the brief (sections 2–7 and 10):

1. **Builder and validation.** `ProjectRequest.builder()` must validate every field and report
   *all* problems in one `ProjectValidationException` (or justify fail-fast in your README).
   The built object must be immutable from callers.
2. **Workflow state machine.** Implement every TODO in `ProjectWorkflowService`. Every invalid
   transition must throw `ProjectLifecycleException` with the project id, current status and operation.
   You decide where the rules live (aggregate or service) — explain why in your README.
3. **Value objects.** Add the validation marked TODO in `domain/`.
4. **Scoring.** `PriorityCalculator` and `PriorityBand` with `BigDecimal`, explicit scale and rounding.
   Scores 5,4,4,3,4,5 must give exactly `84.00` and `HIGH`.
5. **Backlog ordering** in the repository (brief section 10).
6. **Execution.** Derived progress, task status rules, completion only at exactly 100%.
7. **HTTP errors.** An invalid transition should be a `409 Conflict` carrying the project id, current
   status and attempted operation — not a 500.
8. **Demo.** Make `DemoRunner.happyPath()` run end to end with `portal.demo.happy-path=true`.

### B. Frontend — extend and rewire

1. Build the **Backlog** page (`pages/BacklogPage.jsx`) from `GET /api/backlog`.
2. Build the **completion feedback** form (`components/workflow/FeedbackForm.jsx`).
3. The project page currently offers every action at every stage. Make it show **only the actions
   that are valid for the project's current status**. Decide what the backend should tell the
   frontend so the UI never has to duplicate the state machine, then change both sides.
4. When the server rejects a request, the user should see **why** (each validation message),
   not a status code.
5. Business rules belong on the server. Find places where the frontend re-implements or
   hard-codes them and rewire them to use the API.

### C. Tests

Cover the 14 scenarios in section 11 of the brief with JUnit 5. Placeholders are in
`ProjectWorkflowServiceTest`; organise the tests however you like. Tests must not depend on the
wall clock — use the injected `Clock` (`MutableClock` is provided).

### D. Code review of the starter

The starter contains **deliberate design problems in both the backend and the frontend**, beyond the
TODOs. Finding them is part of the exercise. For each one you find, add an entry to `FINDINGS.md`:
*what* the problem is, *why* it matters, and *how* you fixed it (or why you left it).

## 4. Public contract — do not change

We run an additional test suite against your code. Keep these signatures (you may add to them):

- `ProjectRequest.builder()` and `ProjectRequest.builder(Clock)`, with the fluent setters shown in
  `ProjectRequest.Builder` and `build()`.
- On `ProjectRequest`: `getId()`, `getStatus()`, `getBenefits()`, `getTasks()`, `getRequiredBy()`,
  `getSubmittedAt()` → `Optional<Instant>`, `getScoreCard()` → `Optional<ScoreCard>`,
  `progressPercentage()` → `BigDecimal`, `isClosed()`.
- Every public method of `ProjectWorkflowService`, and its constructor
  `(ProjectRequestRepository, PriorityCalculator, Clock)`.
- `PriorityCalculator()` and `calculatePercentage(CriterionScores)` → `BigDecimal`;
  `PriorityBand.fromPercentage(BigDecimal)`; `ProjectStatus.isTerminal()`.
- `InMemoryProjectRequestRepository()` and `sortedBacklog()`.
- The canonical constructors of the records in `domain/`, `ProjectTask.create(...)`,
  `ProjectTask.getId()` / `getCompletedAt()`.
- `ProjectLifecycleException#getProjectId()`, `#getCurrentStatus()`, `#getOperation()`;
  `ProjectValidationException#getViolations()`.
- Existing REST paths in `docs/API.md` (you may add fields and endpoints).

## 5. Rules

- Java 17, no Lombok. `BigDecimal` for money and percentages — never `new BigDecimal(double)`.
- `java.time` everywhere; take time from the injected `Clock`.
- No public setters on `ProjectRequest`; never expose mutable internal collections.
- Keep the data in memory unless you choose the persistence extension below.
- `mvn test` must pass and `npm run build` must succeed on a clean checkout.
- Commit as you go, with meaningful messages. No `target/`, `node_modules/`, `dist/`, IDE files or secrets.

## 6. Optional extensions (pick any; quality over quantity)

- Persist with Spring Data JPA + H2 and add optimistic locking (`@Version`).
- Roles (requester, evaluator, HOD, IT-BA lead) with Spring Security; only an HOD can decide.
- Domain events for submitted / approved / picked / completed, and an activity feed in the UI.
- Configurable scoring weights and approval threshold (validated to total 100%).
- Weighted (effort-based) task progress as an alternative to task count.
- Frontend tests with Vitest + React Testing Library, or a TypeScript migration.
- Export a project as a Markdown requirements summary.

## 7. What to submit

A Git repository (or ZIP of one) containing:

- your code, with `mvn test` and `npm run build` passing;
- this README updated with your **assumptions, design decisions and exact commands**;
- `FINDINGS.md` (task D);
- optionally a Mermaid state or class diagram.

**Suggested time:** about two working days for tasks A–D. Extensions are optional — a small,
correct, well-tested solution beats a large unfinished one.

## 8. How you will be assessed

| Area | Points |
|---|---|
| Domain model, Builder and validation | 20 |
| Workflow state machine and error handling | 20 |
| Scoring, backlog ordering, execution and progress | 15 |
| Backend tests | 10 |
| Frontend: new features, server-driven actions, error display | 15 |
| Code review findings (`FINDINGS.md`) and fixes | 10 |
| Code quality, README, commit history | 10 |

---

## 9. Team Module Ownership & Student 1 Design Decisions

This repository is one integrated application shared by Pair 1:

- **Student 1 — Ansh (`feature/student-1-intake-prioritisation`):** Intake, `ProjectRequest.Builder` & validation, `Sponsor` / `BenefitType`, `BusinessValueEstimate`, `RequirementsAssessment`, `CriterionScores`, `ScoreCard`, `PriorityBand`, `PriorityCalculator`, service methods (`submit`, `startReview`, `recordAssessment`, `score`), frontend intake/scoring/error wiring (`client.js`, `ErrorBanner.jsx`, `NewProjectPage.jsx`, `ScoreForm.jsx`), and Student 1 unit tests.
- **Student 2 — Charvi (`feature/student-2-workflow-delivery`):** Remaining workflow state machine (approval, rejection, rework, resubmit), `sortedBacklog()`, `RequirementsDocumentRef`, `ProjectTask` & progress/completion, `ProjectFeedback`, `409 Conflict` handler, `BacklogPage`, `FeedbackForm`, server-driven `ActionPanel`, and scenarios `08`–`14`.

### Student 1 Key Decisions & Assumptions
- **Collect-all validation:** `ProjectRequest.Builder.build()`, `BusinessValueEstimate`, `RequirementsAssessment`, and `CriterionScores` collect every violation into a single `ProjectValidationException` so the REST API (`400`) and UI show all problems at once.
- **Immutability & time:** `benefits` are defensively copied via `Set.copyOf(...)`, `getTasks()` returns `Collections.unmodifiableList(tasks)`, `submittedAt` is set only on `submit()`, and timestamps / future-date checks use the injected `Clock` (`Asia/Kolkata`).
- **`BusinessValueEstimate` missing values:** `null` is normalized to `BigDecimal.ZERO` so an estimate may record time savings only, cost savings only, or both; neither may be negative and at least one must be positive.
- **Deterministic scoring:** `PriorityCalculator.calculatePercentage` uses `BigDecimal` with explicit scale `2` and `RoundingMode.HALF_UP`; `PriorityBand.fromPercentage` compares with `BigDecimal.compareTo` against inclusive lower bounds (`85.00`, `70.00`, `50.00`).
- **Centralised state transitions:** All workflow transitions live on `ProjectRequest` (accepting `Instant at` from the service's injected `Clock`) and are delegated by `ProjectWorkflowService`. Public `setStatus` / `setPicked` setters have been removed.
- **Server-driven UI:** `NewProjectPage.jsx` and `ScoreForm.jsx` read enums and weights from `/api/reference-data`, and `client.js` / `ErrorBanner.jsx` surface RFC 7807 `violations[]` directly from the backend.

### Student 2 Key Decisions & Assumptions
- **No public status/task setters:** Removed `setStatus`, `setPicked`, and the redundant `picked` boolean (`isPicked()` is derived from `status == PICKED`). `ProjectTask` uses guarded package-private `canTransitionTo` / `transitionTo` invoked only via `ProjectRequest`, preserving `completedAt` only when `DONE`.
- **Execution & completion rules:** Tasks can be added in `PICKED`, `READY_FOR_EXECUTION`, and `IN_PROGRESS`; task statuses update only in `IN_PROGRESS`; execution requires both a BRD reference and at least one task; completion requires `100.00%` progress.
- **Backlog & errors:** `InMemoryProjectRequestRepository.sortedBacklog()` returns both `APPROVED` and `PICKED` projects sorted deterministically (higher `%` → higher Business Impact → earlier `requiredBy` → earlier `submittedAt`). `GlobalExceptionHandler` maps `ProjectLifecycleException` to HTTP `409 Conflict` with `projectId`, `currentStatus`, and `operation`.
- **Server-driven actions UI:** `ProjectResponse` exposes `allowedActions` from `ProjectRequest.allowedActions()`, driving `ActionPanel.jsx` and task status controls in `ProjectDetailPage.jsx`. `BacklogPage.jsx` renders `GET /api/backlog`, and `FeedbackForm.jsx` posts to `/api/projects/{id}/feedback`.

### Implemented Optional Extensions
- **Role-Based Access Control (Spring Security):** Stateless HTTP Basic authentication with `BCryptPasswordEncoder`, `@PreAuthorize` guards (only `HOD` can approve/reject/request rework), RFC 7807 `401`/`403` JSON responses, `GET /api/me`, `LoginPage.jsx` with one-click demo buttons (`requester` / `evaluator` / `hod` / `itba`, passwords `<username>123`), and role-filtered UI actions.
- **Domain Events, Audit Log & Activity Feed:** Immutable `ProjectEvent` / `ProjectEventType` emitted after every successful state change via Spring's `ApplicationEventPublisher` (keeping the 3-arg `ProjectWorkflowService` constructor intact for tests), stored in memory by `ActivityLogService`, exposed at `GET /api/activity` and `GET /api/projects/{id}/activity`, and rendered in `ActivityPage.jsx` and the upgraded **Audit Log & History** card in `ProjectDetailPage.jsx`.
