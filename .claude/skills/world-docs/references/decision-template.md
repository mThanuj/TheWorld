# Decision template

Decisions live in `docs/decisions/README.md`. Every decision has a row in the `## Summary` table and its own section under `## Decisions`. Allocate the next ID with the command in the [documentation map](documentation-map.md).

## When to record a decision

| Event | Record |
|---|---|
| The owner chooses between real alternatives (architecture, mechanics, scope) | A new CONFIRMED decision |
| The owner approves a change that contradicts a CONFIRMED decision | A new decision that supersedes the old one |
| The owner explicitly rejects an approach that is likely to come up again | A REJECTED decision, so it is not re-proposed |
| A recommendation is still unanswered | Nothing in the register. Track it as PROPOSED, or raise an OQ |
| A trivial choice that convention already settles | Nothing |

## Entry format

```markdown
### D-NNN Title

**Status:** CONFIRMED

**Recorded:** YYYY-MM-DD

**Context:** The problem and the forces at play, in 1–3 sentences.

**Alternatives considered:**

| Option | Summary | Why not selected |
|---|---|---|
| A — ... | ... | ... |

**Selected approach:** The chosen option, worded as the owner approved it.

**Rationale:** Why it was chosen.

**Benefits:**

- ...

**Trade-offs:**

- ...

**Consequences:** Concrete effects on design, implementation or tests.

**Affected requirements:** Links to FR, NFR and OQ items, with what changed.

**Future considerations:** Only directions the owner stated; otherwise link an OQ or write "None recorded".

**Supersedes:** D-NNN (only when applicable)

**Implementation:** Not implemented | IMPLEMENTED (paths) | VERIFIED (evidence)
```

Field rules:

- **Recorded:** the date of the session in which the owner approved the decision. Never backdate.
- **Alternatives considered:** list only options that were actually discussed, such as the options table from the interview. Leave out invented alternatives.
- **Rationale:** record the owner's reasons when they gave any. If the owner accepted your recommendation, write "Recommendation accepted:" followed by the recommendation's rationale. If the owner chose without giving a reason, say so, and note whether that choice went against your recommendation. Start any reconstruction with "Inferred:".
- Omit **Supersedes** when nothing is superseded. Omit **Benefits** and **Trade-offs** only when nothing real can be said.

Decisions D-001 to D-031 use an older, shorter field set. Do not rewrite their content, and never backfill Context or Alternatives with invented history. Add those fields only from information the owner supplies. When a new decision resolves or narrows something an older entry lists as open, add one cross-reference line to that entry, such as "Orientation: resolved by [D-032](#d-032-hex-orientation)."

Some statements in the register's intro will no longer hold once new-format entries exist, such as "every rationale begins with Inferred:" or "no decision dates are recorded". When that happens, scope the statement to D-001–D-031 instead of deleting it.

The register's "Recording new decisions" section, which is PROPOSED, lists the older field set. Follow this template, and propose aligning that section with it.

## Superseding

1. Add the new decision with **Supersedes: D-OLD**.
2. Change the old entry's status to `SUPERSEDED by [D-NEW](#d-new-anchor)`. Keep all of its text.
3. Update the old row in the Summary table, and add the new row.
4. Update every requirement, OQ, architecture section and roadmap entry that cited the old decision.

## Rejecting

Record the proposal with **Status:** REJECTED, its context, and the owner's reason. Requirements do not link to rejected decisions.
