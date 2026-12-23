# Documentation standards

## Statuses

`CONTRIBUTING.md#documentation-status-labels` holds the canonical definitions. Use only labels defined there.

The full vocabulary falls on two axes. A requirement or decision can carry one value from each, for example `CONFIRMED; IMPLEMENTED`.

| Axis | Status | Meaning |
|---|---|---|
| Approval | PROPOSED | Suggested, not approved |
| Approval | CONFIRMED | Explicitly approved by the owner |
| Approval | REJECTED | Explicitly declined by the owner |
| Approval | SUPERSEDED | Replaced by a newer decision; kept for history |
| Approval | DEFERRED | Intentionally postponed beyond the current phase |
| Approval | OPEN | Needs clarification |
| Delivery | PLANNED | Approved and scheduled into a milestone |
| Delivery | IN_PROGRESS | Implementation has started |
| Delivery | IMPLEMENTED | Supported by source-code evidence |
| Delivery | VERIFIED | Supported by successful test or CI evidence |
| Value | TBD | A value not yet specified |

If a status you need is missing from `CONTRIBUTING.md`, propose adding it there before its first use. At the time this skill was written, `CONTRIBUTING.md` lacked PLANNED, IN_PROGRESS, REJECTED and SUPERSEDED. Write that table edit as part of the change and get approval for it, like any other edit.

Milestone and task statuses in `roadmap.md` use the owner-confirmed vocabulary `Complete`, `In progress` and `Pending`. Keep that vocabulary.

Approval, implementation and verification are independent. A CONFIRMED requirement can be unimplemented, and an IMPLEMENTED feature can be unverified.

## Evidence

| Claim | Evidence required | Not sufficient |
|---|---|---|
| IMPLEMENTED | Source files whose behaviour satisfies the requirement, cited by path | A class with a matching name |
| VERIFIED (tests) | Named tests that exercise the behaviour, plus a passing run you observed or a CI run that succeeded on a commit containing them | Tests that exist but were not run |
| VERIFIED (CI) | A successful run on the relevant commit (`gh run list`, `gh run view`) | A workflow file |
| Performance target met | A recorded measurement on stated hardware | An estimate |

When evidence is missing, write "verification pending". Never round it up.

## Writing

- Lead with the fact. Use tables for comparisons and lists, and Mermaid only where a diagram clarifies a structure, flow or state machine. Quote Mermaid node labels.
- Mark unknown numbers, formulas and thresholds as TBD, or raise an OQ. Never pick a plausible value.
- Recommendations are PROPOSED until approved. Reconstructed rationale starts with "Inferred:".
- Link to canonical locations ([documentation map](documentation-map.md)) instead of copying text.
- Use relative links and no numbered headings, because numbered headings make anchors fragile. Write status labels in UPPERCASE, and in bold when one introduces a paragraph.
- Omit sections that have nothing real to say. Never leave empty or generic placeholder sections.
- Match the size of the documentation to the feature. A small rule is a table row, not a new file.

## Editing restrictions

While this skill is active:

| Allowed | Not allowed |
|---|---|
| `README.md`, `CONTRIBUTING.md`, `docs/**`, `.claude/skills/world-docs/**` | Java sources and tests, `pom.xml`, dependencies, `.github/workflows/`, `src/main/resources/` runtime configuration, `.gitignore` without approval |
| `git status`, `git diff`, `git log`, `git show`, `gh run list`, `gh run view` | `git commit`, `git push`, `git reset`, `git checkout -- <file>`, `git stash`, `git clean`, any destructive command |

If a documented requirement needs a code change, record it as an implementation task. See the [milestone template](milestone-template.md). Do not write the code.

Run `git status --short` before substantial edits. If a file you need to edit already has uncommitted changes you did not make, tell the owner and leave those changes intact.
