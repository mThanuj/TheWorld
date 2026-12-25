# Documentation map

Where each kind of project knowledge lives. Read only the parts the current topic needs. If a location changes, update this file in the same change.

## Hierarchy

```text
README.md                      Overview, status line, quick start, technology versions
CONTRIBUTING.md                Development conventions, canonical status labels
docs/
├── vision.md                  Long-term vision and non-goals
├── architecture.md            System-wide architecture, architectural constraints
├── roadmap.md                 Milestones, tasks, current position, progress
├── phase-1/
│   ├── scope.md               Authoritative Phase 1 requirements
│   ├── systems/               Detailed system specifications (created on demand)
│   │   └── core-simulation-engine.md        Core simulation engine (Milestone 1.3)
│   └── milestones/            Milestone implementation plans (created on demand)
│       └── 1.3-core-simulation-engine.md    Milestone 1.3 tasks
├── testing/
│   └── testing-strategy.md    Test levels, techniques, tooling, conventions, gates, commands
└── decisions/
    └── README.md              Decision register
```

`systems/` and `milestones/` do not exist until a document needs them. Create one only when it applies:

| Directory | Create a file when | File name |
|---|---|---|
| `docs/phase-1/systems/` | A system needs a domain model, state transitions, edge cases or more detail than a few rows in `scope.md` can hold | `<system>.md`, kebab-case, for example `human-needs.md` |
| `docs/phase-1/milestones/` | A milestone is broken into implementation tasks | `<id>-<slug>.md`, for example `1.3-core-simulation-engine.md` |

Link each new file from `scope.md` (for systems) or `roadmap.md` (for milestones). Add it to the hierarchy above.

## Where to look

| Need | Location |
|---|---|
| Current phase, milestone and task | `docs/roadmap.md#current-position` |
| Milestone status and evidence | `docs/roadmap.md` |
| Requirement by area | `docs/phase-1/scope.md`, section per area |
| Open questions | `docs/phase-1/scope.md#open-questions` |
| Exclusions (DEFERRED) | `docs/phase-1/scope.md#explicit-exclusions` |
| Provisional parameters and TBD values | `docs/phase-1/scope.md#provisional-parameters` |
| Invariants and acceptance criteria | `docs/phase-1/scope.md#state-invariants`, `#acceptance-criteria` |
| Test levels, naming, standards, gates and commands | `docs/testing/testing-strategy.md` |
| Decisions | `docs/decisions/README.md` |
| Architectural constraints | `docs/architecture.md#architectural-constraints` |
| What is implemented today | `docs/architecture.md#current-implemented-architecture`, `README.md#current-capabilities` |
| Status label definitions | `CONTRIBUTING.md#documentation-status-labels` |

## Canonical ownership

Each fact has exactly one canonical home. Everywhere else links to it.

| Fact | Canonical home | Others may |
|---|---|---|
| Requirement statement (FR, NFR) | `scope.md` | Reference the ID and link |
| Detailed behaviour of a system | `systems/<system>.md` | Summarise in one sentence and link |
| Decision, rationale, alternatives | `decisions/README.md` | Cite `D-NNN` |
| Milestone status | `roadmap.md` | Repeat only in the README status line |
| Technology versions | `README.md` (from `pom.xml`) | Link |
| Testing strategy: levels, techniques, conventions, gates | `docs/testing/testing-strategy.md` | Link; `scope.md` keeps NFR-TEST-001, the invariants and the acceptance criteria |
| Architectural constraints | `architecture.md` | Link |
| Status label meanings | `CONTRIBUTING.md` | Use the labels |

A system specification references requirement IDs but never redefines them. A new requirement found while writing a system spec goes into `scope.md` first.

## Identifier prefixes in use

These are authoritative. Never rename or renumber them. A new area gets a short prefix in the same style (for example `FR-RES`, not `FR-RESOURCE`), and the prefix is added to this table.

| Prefix | Area | `scope.md` section |
|---|---|---|
| `OBJ-` | Phase objectives | Objectives |
| `FR-WORLD-` | World representation | World representation |
| `FR-TIME-` | Simulation time | Simulation time |
| `FR-HUMAN-` | Human simulation | Human simulation |
| `FR-AI-` | Human intelligence | Human intelligence |
| `FR-ACT-` | Actions and movement | Actions and movement |
| `FR-RES-` | Resources | Resources |
| `FR-PROD-` | Production | Production |
| `FR-SETTLE-` | Settlements | Settlements |
| `FR-ECON-` | Economy | Economy |
| `FR-POP-` | Population lifecycle | Population lifecycle |
| `FR-PLAYER-` | Player interaction | Player interaction |
| `FR-PERSIST-` | Persistence | Persistence |
| `FR-OBS-` | Observability | Observability |
| `NFR-DET-` `NFR-ARCH-` `NFR-CFG-` `NFR-SCALE-` `NFR-PERF-` `NFR-TECH-` `NFR-TEST-` | Non-functional requirements | Non-functional requirements |
| `INV-` | State invariants | State invariants |
| `AC-` | Acceptance criteria | Acceptance criteria |
| `AC-ENGINE-` | Simulation engine acceptance criteria | `systems/core-simulation-engine.md#acceptance-criteria` |
| `OQ-` | Open questions | Open questions |
| `D-` (three digits) | Decisions | `decisions/README.md` |

## Allocating the next identifier

Always read the current maximum. Never guess it.

```sh
grep -oE 'FR-HUMAN-[0-9]+' docs/phase-1/scope.md | sort -t- -k3 -n | tail -1
grep -oE '^### D-[0-9]{3}' docs/decisions/README.md | tail -1
grep -oE 'OQ-[0-9]{3}' docs/phase-1/scope.md | sort -u | tail -1
```

IDs are never reused, including IDs of superseded, rejected or resolved items.
