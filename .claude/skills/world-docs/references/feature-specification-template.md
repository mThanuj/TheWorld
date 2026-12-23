# Feature specification template

Use this for a system that outgrows a few rows in `scope.md`. Save it as `docs/phase-1/systems/<system>.md` and link it from the matching `scope.md` section.

The requirement statements stay in `scope.md`. The spec cites their IDs and explains behaviour; it does not restate them. Omit any section with nothing real to say, and never leave a heading empty.

```markdown
# <System name>

## Metadata

| Field | Value |
|---|---|
| Requirement IDs | FR-..., NFR-... (links to scope.md) |
| Related decisions | D-... |
| Phase | 1 |
| Milestone | 1.x (link to roadmap.md) |
| Approval status | PROPOSED / CONFIRMED |
| Implementation status | Not implemented / IN_PROGRESS / IMPLEMENTED (paths) / VERIFIED (evidence) |

## Overview

## Objectives

## Scope

## Out of scope

## Functional requirements

## Non-functional requirements

## Domain model

## System behaviour

## Inputs and outputs

## State transitions

## Configuration

## System interactions

## Error handling

## Concurrency and determinism

## Performance considerations

## Persistence

## Observability

## Edge cases

## Testing strategy

## Acceptance criteria

## Future extensibility

## Open questions

## Related documentation
```

## Section guidance

| Section | Content |
|---|---|
| Overview | What the system is for, in 2–4 sentences. |
| Objectives | The outcomes the system must achieve, traced to OBJ or FR IDs. |
| Scope / Out of scope | Bullet lists. Out-of-scope items link to DEFERRED exclusions where they exist. |
| Functional and non-functional requirements | A table of the IDs from `scope.md`, each with a one-line summary and a link. New requirements are added to `scope.md` first. |
| Domain model | Components, data and their relationships. A Mermaid class or flow diagram if it helps. Field names are PROPOSED until approved. |
| System behaviour | What happens each tick or on each event, in schedule order. |
| Inputs and outputs | What the system reads and writes, and which components. |
| State transitions | A Mermaid `stateDiagram-v2` for entities with a lifecycle. |
| Configuration | Configurable parameters, each with its value or TBD and a link to the provisional parameters. |
| System interactions | Systems it depends on and systems that depend on it, with their order. |
| Error handling | Invalid configuration, impossible states, and how each failure surfaces. |
| Concurrency and determinism | Thread ownership, randomness sources, and iteration-order rules (NFR-DET, NFR-ARCH). |
| Performance considerations | Costs at the Standard profile. No numeric claims without measurements. |
| Persistence | What the system adds to a save (FR-PERSIST-005). |
| Observability | Events, metrics, inspection views and decision traces. |
| Edge cases | Concrete situations, each with the expected behaviour. |
| Testing strategy | Unit, scenario, determinism and invariant tests specific to the system, citing INV IDs. |
| Acceptance criteria | Testable statements with IDs (`AC-<SYSTEM>-NN`, or AC rows in `scope.md`) and the requirements each one covers. |
| Future extensibility | Only directions the owner stated, or deferred items. |
| Open questions | OQ IDs from `scope.md`. Add new ones there first. |
| Related documentation | Links to scope sections, decisions, architecture sections and milestone plans. |
