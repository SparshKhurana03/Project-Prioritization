# Findings — code review of the starter

One entry per problem you found in the starter code (beyond the TODOs).

| # | Where (file / class) | What is wrong | Why it matters | What I did |
|---|---|---|---|---|
| 1 | `backend/.../domain/ProjectRequest.java` (constructor) | Sets `this.submittedAt = now` when creating a `DRAFT`. | Breaks the lifecycle contract (`submittedAt` must only be set when submitted, not when drafted); caused `ProjectRequestBuilderTest` and `ProjectApiTest` to fail. | Removed `this.submittedAt = now` from the constructor so drafts start with `Optional.empty()`. |
| 2 | `backend/.../domain/ProjectRequest.java` (`benefits`) | Stores the caller's `Set<BenefitType>` reference directly without copying. | Callers can mutate the `Set` after `.build()`, silently corrupting the supposedly immutable aggregate. | Validated non-empty / no nulls in `Builder.build()` and stored an immutable copy via `Set.copyOf(b.benefits)`. |
| 3 | `backend/.../domain/ProjectRequest.java` (`getTasks()`) | Returns the internal mutable `ArrayList<ProjectTask>` directly. | External callers can call `.add()` or `.clear()` and bypass workflow and progress invariants. | Returned `Collections.unmodifiableList(tasks)`. |
| 4 | `backend/.../domain/ProjectRequest.java` (`Builder.build()`) | Only validated `requesterName` and `department`, failing fast on the first error. | Allowed invalid drafts (missing sponsor, empty benefits, >500-word summary, non-future `requiredBy`) and violated the collect-all `violations[]` API contract. | Added validation for all 9 fields (including 500-word limit and future date via injected `Clock`), collecting all violations into one `ProjectValidationException`. |
