# Vision

**Status.** This document describes the direction of The World, not commitments. Phase 1 commitments live in [phase-1/scope.md](phase-1/scope.md). No phases beyond Phase 1 are defined, and no mechanics have been specified for geopolitics. Decisions are cited as D-0NN and recorded in the [decision register](decisions/README.md). Status labels are defined in [CONTRIBUTING.md](../CONTRIBUTING.md#documentation-status-labels).

## Core philosophy

The World is a long-term civilization simulation and geopolitical strategy game. Humans, communities, economies, settlements and eventually nations develop through autonomous simulation rather than through scripted progression.

Three principles follow from this:

- The simulation drives the world. Individual humans act on their own needs, attributes and decisions (D-007, D-008, D-009).
- The player guides a civilization and does not puppeteer it (D-016).
- Development is incremental. Each stage is built and validated before the next is detailed (D-031).

## Autonomous civilization simulation

Every human is an individual agent with independent needs, attributes, behaviours and decision-making capability (D-007, D-009). Each human chooses actions through Utility AI (D-008). Agents live in a world of natural resources and a dynamic environment (D-010, D-024).

Phase 1 targets a small autonomous civilization (D-002). The [Phase 1 objectives](phase-1/scope.md#objectives) define that scale. None of it is implemented yet. The only capabilities in the repository are the build, configuration loading, logging, test and CI infrastructure described in [architecture.md](architecture.md#current-implemented-architecture).

## Player influence and geopolitical strategy

The player should have meaningful control and strategic influence over a civilization without directly controlling every individual human. In Phase 1 the player influences the simulation indirectly through priorities and incentives (D-016). Priorities may influence decisions but never guarantee compliance (FR-AI-004), and during normal gameplay the player cannot override an individual human's decisions (FR-PLAYER-007).

The long-term genre is geopolitical strategy. The influence model for it is not defined. Phase 1 covers only the indirect influence described in [scope.md](phase-1/scope.md#player-interaction), and no mechanics have been specified for geopolitics.

## Emergent behaviour

The simulation should produce emergent behaviour through interactions between individual agents, natural resources, environmental conditions, economic systems, social structures and political institutions. Phase 1 applies this principle to the following areas:

- Settlements form from population concentration and infrastructure and are not placed directly (D-013).
- Occupations specialize from behaviour and are not assigned (D-027).
- Exchange arises from autonomous barter between humans (D-014).
- Population changes through aging, reproduction and mortality (D-015).

Social structures and political institutions are part of the long-term vision. Phase 1 excludes formal government and advanced social behaviour (see [explicit exclusions](phase-1/scope.md#explicit-exclusions)).

## Long-term ambition

The long-term ambition is a world that can progress from primitive human civilization towards complex societies, national economies and geopolitical competition. Phase 1 is the first step only. Later stages are not specified, and this document makes no commitment about their content, order or timing.

## Future evolution of civilization and economies

The directions below come from confirmed decisions and the Phase 1 exclusions. They are intentions, not plans.

- **Economy.** Barter evolves towards a monetary economy in future phases (D-014). Currency, banking, taxation and formal financial institutions are deferred.
- **Execution.** Phase 1 runs on a dedicated simulation thread, with parallel execution as a future direction (D-017). The [architecture](architecture.md#future-parallelization) records how Phase 1 preserves that path.
- **Human cognition.** Phase 1 gives humans global knowledge through a perception interface. Local perception, memory and learning come later (D-025).
- **Society.** Civilization progresses from primitive settlements towards complex societies, national economies and geopolitical competition. The mechanics are TBD.
- **Deferred items.** The full list of deferred work is in [scope.md](phase-1/scope.md#explicit-exclusions). Deferred work stays deferred until that file changes.

## High-level non-goals

Each non-goal below is derived from confirmed material.

| Non-goal | Source |
|---|---|
| Directly controlling individual humans during normal gameplay | D-016, FR-PLAYER-007 |
| Scripted settlements, occupations or economic roles in place of emergence | D-013, D-027 |
| An engine shaped by its presentation layer | D-001, NFR-ARCH-001 |
| Committing to future-phase detail before earlier phases are validated | D-031 |

For the full Phase 1 exclusions, see [scope.md](phase-1/scope.md#explicit-exclusions).

## Separation between simulation and presentation

The simulation engine must remain independent of its presentation layer (D-001, NFR-ARCH-001). Phase 1 uses a CLI as its only presentation layer. The CLI never mutates simulation state directly. It submits commands, and the simulation processes them at tick boundaries (NFR-ARCH-003).

Phase 1 provides no presentation layer other than the CLI (see [explicit exclusions](phase-1/scope.md#explicit-exclusions)). The [architecture](architecture.md#architectural-constraints) holds the canonical constraints that protect the boundary.
