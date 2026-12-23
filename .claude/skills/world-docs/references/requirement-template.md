# Requirement template

Requirements live as table rows in the matching area section of `docs/phase-1/scope.md`. Use the [documentation map](documentation-map.md) to find the prefix and section, and to allocate the next number.

## Row format

```markdown
| ID | Requirement | Decisions | Status |
|---|---|---|---|
| FR-HUMAN-010 | Every human has <one observable property or behaviour>. | D-009 | CONFIRMED |
```

| Column | Rule |
|---|---|
| ID | The next unused number for the prefix. Never reuse or renumber. |
| Requirement | One testable behaviour in plain present tense, matching the existing rows. State what, not how. Write numbers only if the owner approved them; otherwise write TBD and link an OQ. |
| Decisions | Every `D-NNN` the requirement depends on. A new requirement with no decision behind it usually needs one; see the [decision template](decision-template.md). |
| Status | The approval status, then a delivery status when there is evidence, for example `CONFIRMED; IMPLEMENTED in ConfigLoader.java, VERIFIED by ConfigLoaderTest`. Link open points as `; see [OQ-NNN](#open-questions)`. |

## When to create an identifier

Create one when the statement is something a test or a reviewer could check, and something that later work depends on. Implementation details, examples and explanatory notes are not requirements. Put them in the system specification or as prose under the table.

## Changing a requirement

- **Clarifying wording without changing meaning:** edit in place.
- **Changing meaning:** this needs the owner's approval of the new statement. Record a decision when the change reverses or replaces a CONFIRMED choice. Keep the ID when the requirement is the same capability with a new statement. Allocate a new ID, and mark the old row SUPERSEDED with a pointer, when the capability itself is replaced.
- **Dropping it from the phase:** mark it DEFERRED and add it to `#explicit-exclusions`. If the owner rejects it outright, mark it REJECTED. Never delete the row.

## Traceability

| Link | Where it is recorded |
|---|---|
| Requirement → decision | The Decisions column |
| Requirement → milestone | The `roadmap.md` milestone scope column |
| Requirement → system specification | The spec's Metadata, plus a link from the scope section |
| Requirement → acceptance criteria | AC rows in `scope.md` or the spec name the IDs they cover |
| Requirement → implementation and tests | The Status column, or the spec's Metadata, citing paths |

## Open questions

Add each unresolved point as an `OQ-NNN` row in `scope.md#open-questions`, with the requirements it affects.

When the owner resolves a question, move its row to a `### Resolved questions` table directly below the open questions. Create that table the first time it is needed. It has the columns ID, Question, Resolution and Decision. Never delete the row or reuse the ID.

When the owner answers only part of a bundled question, keep the row open under its existing ID. Narrow the text to the parts still open, and add "<part> is resolved by [D-NNN](...)" to it.
