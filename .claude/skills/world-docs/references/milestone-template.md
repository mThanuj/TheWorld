# Milestone template

Use this when a milestone with a sufficiently complete specification is broken into implementation tasks. Save it as `docs/phase-1/milestones/<id>-<slug>.md` and link it from that milestone's row in `docs/roadmap.md`. The roadmap stays canonical for milestone status.

This skill plans tasks. It does not implement them. A task is complete when its completion evidence exists, not when its documentation is written.

```markdown
# Milestone <id> — <deliverable>

## Metadata

| Field | Value |
|---|---|
| Roadmap entry | link to roadmap.md row |
| Requirements | FR-..., NFR-... |
| Decisions | D-... |
| Specifications | links to systems/*.md |
| Prerequisite milestones | ids |
| Status | Pending / In progress / Complete (mirrors roadmap.md) |

## Objective

## Tasks

### <id>.1 — <task name>

| Field | Value |
|---|---|
| Objective | One sentence |
| Prerequisites | Earlier tasks, milestones or decisions |
| Requirements | IDs this task satisfies, fully or partly |
| Deliverables | Classes, configuration, tests and docs to produce (proposed names) |
| Architectural constraints | Relevant constraints and decisions |
| Testing | The tests that must exist and pass, citing INV and AC IDs |
| Acceptance criteria | Observable conditions for done |
| Completion evidence | Commit, passing test names, and the CI run on that commit |
| Status | PLANNED / IN_PROGRESS / IMPLEMENTED / VERIFIED |

## Open questions

## Completion criteria
```

Task sizing: one task should be reviewable in one sitting and verifiable by its own tests, leaving the build green. Split any task that spans several systems, or that needs an unresolved OQ for only part of its work.

Record class and package names as PROPOSED. They become IMPLEMENTED only when the code exists. Leave the actual design and code to the owner, who prefers hands-on implementation.
