# Interview workflow

## Classify the input

| Input | Handling |
|---|---|
| New idea or requirement | Stages 1–6 |
| Clarification of an existing item | Locate the item, then Stage 2, then Stage 3, then persist |
| Change to a CONFIRMED item | [Conflicts](#conflicts), then Stages 2–6 |
| Design question | Stage 2. Persist only what the owner approves. |
| Progress update | Sync procedure in the [review checklist](review-checklist.md) |
| Documentation request with explicit content | Edit within the approved scope, then Stage 6 |
| Short reply (`B`, `A+C`, `yes`, `B but X`) | [Short replies](#short-replies) |

## Stage 1: understand

Read the relevant docs before asking anything. Use the [documentation map](documentation-map.md). Then establish:

- The goal, and why it is needed.
- Its phase and milestone, and whether it is a new feature or a change to an existing one.
- The systems, requirements and decisions it touches.
- Any conflict with a CONFIRMED decision, a requirement, or an exclusion (DEFERRED).
- Whether it fits scope. Classify it as one of: mandatory for Phase 1, optional improvement, exploratory experiment, or future phase. Ask whether a simpler approach would meet the need and keep the long-term direction.

State your understanding back in 1–3 sentences only when the intent is ambiguous.

## Stage 2: clarify

Ask one question per message. Group questions, at most three, only when they are independent and their answers don't change each other's options. Never ask something the docs or the project conventions already answer.

Choose the question's form by what it asks:

| The question | Form |
|---|---|
| Chooses between real approaches (architecture, mechanics, scope, trade-offs) | The options format below |
| Asks for information only the owner has, with no genuine alternatives (an intent, a name, a value the owner already has in mind, the meaning of a term) | A direct question in one or two sentences, with a suggested default if one exists |

Write a choice between approaches in this shape:

```markdown
### Decision — <topic> (<OQ or requirement IDs it resolves>)

<One-sentence question.>

| | A — <name> | B — <name> | C — <name> |
|---|---|---|---|
| Approach | ... | ... | ... |
| Complexity | Low/Medium/High | ... | ... |
| Architectural consequences | ... | ... | ... |
| Effect on existing systems | ... | ... | ... |
| Long-term scalability | ... | ... | ... |
| Fit for current phase | ... | ... | ... |

<One or two lines on each option's main advantage and disadvantage.>

**Recommendation: <letter>.** <Rationale, citing the relevant D-NNN, FR, NFR and constraint IDs where they exist.>

Reply with a letter, a combination, or your own approach.
```

- Use 2–4 real options. Do not pad the list. Include the simplest option that meets the need.
- When the topic conflicts with existing docs, the options must include keeping the existing decision.
- Adapt the table rows to the topic, and drop rows that don't distinguish the options.

## Stage 3: confirm

| Owner reply | Treat as |
|---|---|
| A letter, a combination, or "go with B" | Approval of exactly that option |
| "B, but <change>" | Approval of B with the change. Restate the change in the summary. |
| "yes" or "approved", in reply to a specific proposal you stated | Approval of that proposal as stated |
| A custom approach | Approval of the custom approach. Raise any conflicts it creates before persisting. |
| A question back, "interesting", silence, or a change of topic | Not approval |
| Your recommendation left unanswered | Not approval. It stays PROPOSED. |
| An answer that contradicts a CONFIRMED item | Not yet approval. See [Conflicts](#conflicts). |

After an approval:

1. Summarize the decision, its direct implications, the affected systems and documents, and any assumptions that remain.
2. Persist it now (Stage 5). Do not batch it up for later.
3. In the same message, under the completion report's **Next step**, ask the next unresolved question in the Stage 2 format. If nothing remains, say the topic is complete.

### Short replies

A short reply answers the most recent question asked in this conversation. If no question is pending in the conversation, look for pending items in the docs (PROPOSED items and OQ rows). If exactly one matches, confirm with the owner which question the reply answers. If none match, ask what it refers to. Never apply a short reply to a guessed question.

## Stage 4: expand

Once the behaviour is understood, write it up with the [feature specification template](feature-specification-template.md), or as rows in `scope.md` for small items. Include only the sections that apply. Write unknown numbers, formulas and thresholds as TBD or OQ, and label your own design suggestions PROPOSED.

## Stage 5: persist

What may be written depends on approval:

| State | Where it may be written |
|---|---|
| CONFIRMED by the owner | Its canonical locations: register, `scope.md`, system spec, `architecture.md`, and any range or status line that cites it. Add each new requirement ID to the scope column of the milestone in `roadmap.md` that implements it. If the milestone is unclear, ask. |
| Unresolved, and the owner explicitly asked to add, record or note it | One `OQ-NNN` row in `scope.md#open-questions`, phrased as the open question. It may list the options and your recommendation, marked PROPOSED, so a later session can resume. If the question blocks a milestone, add its ID to that milestone's row in `roadmap.md`. Nowhere else. |
| Unresolved, and the owner did not ask | Nothing. Keep it in the conversation. |

Rules:

- Never write unapproved content into a CONFIRMED decision entry or a CONFIRMED requirement row.
- Change only what the approved decision requires: its entries, cross-references to it, quoted ranges, and statements it makes untrue. Do not reword, restructure or "improve" anything else.
- Before editing, list the files you will change when the change creates a document, supersedes a decision, or goes beyond recording the approved decision itself. Wait for a go-ahead. Recording an approved decision in its canonical places needs no extra confirmation.
- Keep one decision per register entry. Resolve or narrow OQs as described in the [requirement template](requirement-template.md#open-questions).
- Never commit or push.

## Stage 6: review

Run the after-update checks in the [review checklist](review-checklist.md#after-every-update), then give the completion report.

## Conflicts

When the input contradicts a CONFIRMED decision, a CONFIRMED requirement, or an exclusion:

1. Quote the conflicting item with its ID and link, and say in one sentence why they conflict.
2. Ask using the Stage 2 format. The options normally include:
   - Keep the existing item. Record the idea as DEFERRED or as an OQ.
   - Meet the underlying need within current scope, for example by extending an existing system.
   - Supersede the existing item.
   Add a recommendation.
3. Supersede only on an explicit selection of that option. Then follow [Superseding](decision-template.md#superseding).

When the implementation deviates from the docs, report the deviation. Never rewrite a requirement to match the code.
