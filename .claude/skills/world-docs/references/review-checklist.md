# Review checklist

## After every update

Run these checks before reporting. Fix anything that fails.

1. Run `python3 -I .claude/skills/world-docs/scripts/check_docs.py` from the repository root, or pass the root path as the argument. It reports broken relative links and anchors, duplicate headings, IDs that are cited but never defined, and IDs that are defined twice. It must report 0 problems.
2. Read your own `git diff`. Every changed line must trace to the approved change: no drive-by rewording, and no edits outside the [allowed files](documentation-standards.md#editing-restrictions).
3. Each new or changed ID is unique, uses the correct prefix, and is the next number in sequence.
4. Ranges and counts quoted elsewhere are still correct. These are the decision range in `README.md` and `CONTRIBUTING.md` and the OQ range in `CONTRIBUTING.md`.
5. Every status claim has evidence that meets the [evidence rules](documentation-standards.md#evidence).
6. No unapproved content appears in a CONFIRMED decision entry or requirement row.
7. Every new requirement appears in its milestone's scope column in `roadmap.md`. Every new OQ that blocks a milestone appears in that milestone's row.

Then report in this format, leaving out any section that is empty:

```markdown
### Confirmed decisions
### Documentation updated
### Impacted systems
### Open questions
### Implementation impact
### Verification
### Next step
```

- **Documentation updated:** list each file and why it changed.
- **Implementation impact:** list new or changed implementation tasks. Don't write code.
- **Verification:** say what was checked, for example "check_docs.py: 0 problems", and what remains unverified.

## Review mode

Find problems and report them. Do not make substantive changes without approval.

| Severity | Examples |
|---|---|
| Critical | Two CONFIRMED items contradict each other. An IMPLEMENTED or VERIFIED claim has no evidence. A requirement contradicts an exclusion. |
| High | A CONFIRMED requirement is ambiguous or untestable. A requirement has no decision or milestone trace. An unapproved assumption is presented as CONFIRMED. |
| Medium | Duplicated canonical content. A stale status or range. A requirement implied by a decision is missing. |
| Low | Wording, formatting, a non-canonical link target. |

For each finding, give the severity, location (file and ID), problem, and a recommended correction. Order findings by severity.

## Sync mode

Compare the repository with the docs. The docs follow the evidence for status only. Requirements never change to match the code.

In the [development workflow](../../../../CONTRIBUTING.md#development-workflow), sync is steps 14 and 15. It runs after the owner has pushed the implementation and the review has approved it, and the owner commits the result.

1. Run `git status --short` and `git log --oneline -15`. Read `docs/roadmap.md#current-position`.
2. For each claim in scope (README capabilities, roadmap evidence, architecture "Current implemented architecture", IMPLEMENTED or VERIFIED statuses), open the cited source files and tests.
3. For CI evidence, run `gh run list --limit 5 --json headSha,conclusion,databaseId` and match runs to commits.
4. Update only factual implementation and verification statuses that the evidence supports. Any behaviour that differs from a requirement is a discrepancy: report it.
5. Never run the build or tests, or change code, unless the owner asks. If a status depends on a test run that hasn't happened, write "verification pending".

## Status mode

Report from the docs and the evidence, without editing anything:

- Phase, milestone and task.
- Completed, in-progress and pending milestones.
- Blockers.
- Outstanding decisions: OQs that block the next milestone.
- Implementation evidence.
- Test and CI status, including the latest run on HEAD.
- Recommended next action.

## Audit mode

A full Review-mode pass over all documents, plus:

| Area | Check |
|---|---|
| Requirement traceability | Every FR and NFR has a decision, a milestone mapping, and an acceptance criterion or invariant. |
| Decision traceability | Every decision is cited by at least one requirement. Superseded decisions point forward. |
| Hierarchy | Canonical ownership in the [documentation map](documentation-map.md) is respected, with no duplicates. |
| Links | `check_docs.py` reports 0 problems. |
| Architecture | Proposed mechanisms are labelled. Nothing contradicts the constraints. |
| Implementation | Sync-mode results. |
| Acceptance criteria | Testable, with thresholds or TBD links. |
| Open questions | Still relevant, and placed against the milestones they block. |
| Scope boundaries | No Phase 1 requirement depends on a DEFERRED capability. |
| Technical debt and unverified claims | Listed with locations. |

End with a prioritized action list.
