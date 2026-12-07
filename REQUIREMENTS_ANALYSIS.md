# Requirements analysis — Project Prioritisation Portal

| File | What it is | Used for the exercise? |
|---|---|---|
| `Project_Prioritization_Software_Requirements_Draft_V1 (1).docx` | Full product requirements (draft v1) for project intake → scoring → approval → resource planning → delivery → benefits | Context. The exercise is a slice of it. |
| `Project_Prioritisation_Portal_Final_Intern_Exercise.pdf` | Java 17 backend coding brief with rules, 14 test scenarios and a 100-point rubric | **Primary spec** for the starter and reference code. |

---

## 1. What the full product needs (docx)

**Objective.** One governed path for a project from request to benefits realisation:
`DRAFT > SUBMITTED > SCORED > READY FOR APPROVAL > HOD REVIEW > APPROVED > RESOURCE PLANNING > EXECUTION > COMPLETED > BENEFITS REVIEW`.
The system never chooses scores, approves, or validates benefits on its own.

**Core rules**
- Each project has exactly one active category and one accountable Project Owner; each category has one active Category Head.
- Only submitted projects are scored; the Category Head enters six criteria 1–5 manually.
- Priority % = Σ(score × weight) ÷ 5 with weights 25/20/15/15/15/10; ranking is **within a category**.
- Approval threshold defaults to 75% (configurable); eligibility is not approval — the HOD decides (Approve / Reject / Rework Required).
- Resource management is switchable per organisation, category or project type. When off, delivery is project → modules with target dates, no named resources.
- Everything significant is traceable; inactive categories/resources cannot be used for new records.

**Modules (14):** categories, resource master, intake, prioritisation, approval workflow, resource planning, execution & tasks (Project → Module → Task), progress & health, change & extension, documents (versioned), benefits & ROI, dashboards & reports (Excel/PDF), email notifications, audit & permissions.

**Non-functional:** API-first with OpenAPI; OIDC/OAuth 2.0 (Entra ID allowed); backend-enforced RBAC with record-level scope; TLS, rate limiting, input/file validation, malware-scan hook; migrations, backup/restore; pagination and indexed filters; structured logs and correlation IDs; accessibility; secure SDLC (SAST, dependency/secret scanning, SBOM).

**Still open (docx §16):** threshold equality and rounding, HOD mapping and delegation, capacity units, progress weighting, health formulas, change-request paths, ROI formulas, document rules, the full permission matrix, report definitions, notification matrix, NFR targets, default delivery mode.

## 2. What the PDF exercise covers

| Product capability (docx) | In the PDF? | How the starter treats it |
|---|---|---|
| Intake with mandatory fields | Yes — Builder, DRAFT only, 500-word summary, future date | Builder exists; most validation is the candidate's job |
| Scoring 6 criteria, 25/20/15/15/15/10 | Yes — identical formula, BigDecimal, 84.00% example | Calculator stubbed |
| Priority bands | Yes (PDF only: CRITICAL/HIGH/MEDIUM/LOW) | Stubbed |
| Approval threshold 75% | **No** — any SCORED project can be decided | Not modelled; an extension |
| HOD decision with rework | Yes (approve / reject / requestRework → resubmit) | Stubbed |
| Category, Category Head, in-category ranking | **No** — replaced by business unit and one global backlog | Interview question |
| Requirement document | Yes, but **after** approval (BRD on PICKED) | Stubbed |
| Project → Module → Task, resources | Partly — Project → Task only, no resources | Tasks only |
| Progress roll-up | Yes — done ÷ total, completion at exactly 100% | Stubbed |
| Health (On Track / At Risk / Delayed) | No | Extension |
| Change requests, extensions, baselines | No | Out of scope |
| Benefits & ROI | Light — optional post-completion feedback | Frontend form stubbed |
| Audit trail | Not required | Status history is provided (`StatusChange`) |
| REST API, UI | "Bonus only" in the PDF | **Provided** in the starter so the candidate can focus on the domain |
| Auth / RBAC | Out of scope | Extension |

## 3. Decisions baked into the starter and reference

| Topic | Decision |
|---|---|
| Time zone | `Asia/Kolkata` via an injected `Clock` |
| Percent precision | Scale 2, `HALF_UP`; bands by `>=` lower bounds |
| Threshold equality | Not applicable (no threshold in the exercise) |
| Backlog | APPROVED + PICKED; PDF tie-break order, then project id for a total order |
| Tasks | Can be added from PICKED to IN_PROGRESS; status changes only IN_PROGRESS |
| Terminal states | REJECTED, COMPLETED; `isClosed()` true for both |
| Errors | RFC 7807: 400 with `violations`, 404, 409 with id/status/operation |
| UI actions | Driven by `allowedActions` from the server (reference); the starter deliberately shows everything |
