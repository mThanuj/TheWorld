# Phase 1 scope

This is the authoritative specification of Phase 1 of The World. Requirements are stated here once and referenced elsewhere by identifier. Each requirement traces to a confirmed decision in the [decision register](../decisions/README.md). Status labels (CONFIRMED, IMPLEMENTED, VERIFIED, PROPOSED, DEFERRED, OPEN, TBD) are defined in [CONTRIBUTING.md](../../CONTRIBUTING.md#documentation-status-labels).

Unless a requirement says otherwise, its status is **CONFIRMED**: approved, but not implemented. The simulation engine is not operational yet. The Phase 1 capabilities in the repository are the build, configuration loading, logging, test and CI infrastructure, and the first engine building blocks (the simulation clock and calendar, the engine lifecycle, the simulation context, the system abstraction, the system schedule, synchronous execution of single ticks, the monotonic time source and the fixed-rate pacing arithmetic), described in the [architecture](../architecture.md#current-implemented-architecture).

## Contents

- [Objectives](#objectives)
- [Functional requirements](#functional-requirements)
  - [World representation](#world-representation)
  - [Simulation time](#simulation-time)
  - [Human simulation](#human-simulation)
  - [Human intelligence](#human-intelligence)
  - [Actions and movement](#actions-and-movement)
  - [Resources](#resources)
  - [Production](#production)
  - [Settlements](#settlements)
  - [Economy](#economy)
  - [Population lifecycle](#population-lifecycle)
  - [Player interaction](#player-interaction)
  - [Persistence](#persistence)
  - [Observability](#observability)
- [Non-functional requirements](#non-functional-requirements)
- [Performance targets](#performance-targets)
- [Testing strategy](#testing-strategy)
- [Acceptance criteria](#acceptance-criteria)
- [Explicit exclusions](#explicit-exclusions)
- [Open questions](#open-questions)
- [Provisional parameters](#provisional-parameters)

## Objectives

Phase 1 produces a playable prototype of a small autonomous civilization (D-002):

| ID | Objective | Decisions |
|---|---|---|
| OBJ-01 | Simulate a configurable, medium-scale hexagonal world generated reproducibly from a seed. | D-003, D-004, D-005, D-022 |
| OBJ-02 | Advance the world in fixed ticks of 10 simulated minutes, independent of real time. | D-006, D-023 |
| OBJ-03 | Represent every human as an individual autonomous agent with biological needs who chooses actions through Utility AI. | D-007, D-008, D-009 |
| OBJ-04 | Let settlements, occupations and a barter economy emerge from agent behaviour, resources and environment. | D-010, D-013, D-014, D-024, D-026, D-027 |
| OBJ-05 | Model aging, reproduction and mortality so the population grows and declines. | D-015 |
| OBJ-06 | Give the player indirect influence through priorities and incentives in a CLI prototype whose simulation engine is independent of the CLI. | D-001, D-016 |
| OBJ-07 | Save and restore simulations as local JSON files. | D-021 |
| OBJ-08 | Make the simulation observable and verifiable through structured logging, inspection, events, metrics and comprehensive automated tests. | D-029, D-030 |

## Functional requirements

### World representation

| ID | Requirement | Decisions | Status |
|---|---|---|---|
| FR-WORLD-001 | The world consists of hexagonal geographical tiles. | D-003, D-004 | CONFIRMED |
| FR-WORLD-002 | Tiles are addressed with axial coordinates. | D-004 | PROPOSED as the initial coordinate representation; see [OQ-001](#open-questions) |
| FR-WORLD-003 | World dimensions are configurable. | D-022 | CONFIRMED |
| FR-WORLD-004 | World generation is procedural and seeded: the same seed and configuration always produce the same world. | D-005 | CONFIRMED |
| FR-WORLD-005 | Tiles have a terrain type and geographical properties. | D-003 | CONFIRMED; catalogue [OQ-003](#open-questions) |
| FR-WORLD-006 | Generation distributes natural resources across tiles. | D-005, D-010 | CONFIRMED |
| FR-WORLD-007 | Generation places the initial human population. | D-005 | CONFIRMED; rules [OQ-015](#open-questions) |
| FR-WORLD-008 | Terrain determines accessibility and movement cost. | D-011 | CONFIRMED |
| FR-WORLD-009 | The environment is dynamic, with simplified temperature, precipitation, day/night cycles and seasons. | D-024 | CONFIRMED; model [OQ-014](#open-questions) |

### Simulation time

| ID | Requirement | Decisions | Status |
|---|---|---|---|
| FR-TIME-001 | The simulation advances in fixed ticks. | D-006, D-034, D-039 | CONFIRMED. The tick counter is IMPLEMENTED in `SimulationClock` ([architecture](../architecture.md#simulation-time-lifecycle-and-context)) and VERIFIED by tests ([task 1.3.2](milestones/1.3-core-simulation-engine.md#132--simulation-clock-and-calendar)). `TickExecutor` executes one tick synchronously and advances the counter by exactly one after every system has succeeded: IMPLEMENTED and VERIFIED by tests ([task 1.3.6](milestones/1.3-core-simulation-engine.md#136--synchronous-fixed-tick-execution)). No tick loop or simulation thread exists yet (task 1.3.7). |
| FR-TIME-002 | A tick represents 10 simulated minutes by default. | D-023, D-052 | CONFIRMED. IMPLEMENTED as the configuration value `minutesPerTick: 10`, validated as positive and VERIFIED by tests. No tick engine exists yet. |
| FR-TIME-003 | Execution speed is configurable. | D-006, D-033, D-052 | CONFIRMED. The configuration value `ticksPerSecond` (default 1) is IMPLEMENTED and validated. `TickPacer` derives the pacing period from a ticks-per-second value and is IMPLEMENTED and VERIFIED by tests (increment 1.3.7.2 of [task 1.3.7](milestones/1.3-core-simulation-engine.md#137--dedicated-simulation-thread-and-pacing)). `SimulationEngine` passes the configured value to the `TickPacer` it creates (increment 1.3.7.3), but no engine loop paces ticks yet. Runtime speed values [OQ-032](#open-questions). |
| FR-TIME-004 | Simulated time is separate from real-world time. | D-006, D-034, D-067 | CONFIRMED. `SimulationClock` and `SimulationCalendar` take no real-time input, and their simulated time does not depend on `ticksPerSecond`: IMPLEMENTED and VERIFIED by tests ([task 1.3.2](milestones/1.3-core-simulation-engine.md#132--simulation-clock-and-calendar)). The monotonic time source that pacing will read is IMPLEMENTED in the separate `com.theworld.simulation.pacing` package, and architecture rules keep simulated time, systems and `SimulationContext` from depending on it ([task 1.3.7](milestones/1.3-core-simulation-engine.md#137--dedicated-simulation-thread-and-pacing), increment 1.3.7.1). The pacing arithmetic `TickPacer` is in the same package and has no simulated-time input (increment 1.3.7.2). Real-time pacing of a running engine does not exist yet (task 1.3.7). |
| FR-TIME-005 | The simulation can be started, paused, resumed and stopped. | D-006, D-017, D-032, D-047, D-050 | CONFIRMED. The lifecycle states and operations are IMPLEMENTED in `EngineStatus` and `EngineLifecycle` and VERIFIED by tests ([task 1.3.3](milestones/1.3-core-simulation-engine.md#133--engine-lifecycle-and-state-management)). `SimulationEngine` owns a lifecycle and reports its status (increment 1.3.7.3), and its `start()` moves it from READY to RUNNING (increment 1.3.7.4 of [task 1.3.7](milestones/1.3-core-simulation-engine.md#137--dedicated-simulation-thread-and-pacing)). The engine exposes no pause, resume or stop yet, and no command changes the lifecycle. Command acceptance per state [OQ-031](#open-questions) |
| FR-TIME-006 | Ticks can be advanced manually, one at a time, for debugging. | D-006, D-051 | CONFIRMED |
| FR-TIME-007 | Simulation systems run in a deterministic order within each tick. | D-006, D-017, D-038, D-062 | CONFIRMED. The system abstraction `SimulationSystem` is IMPLEMENTED ([task 1.3.4](milestones/1.3-core-simulation-engine.md#134--simulation-context-and-system-abstraction)). `SystemSchedule` keeps registered systems in registration order, validates their identifiers and rejects duplicates: IMPLEMENTED and VERIFIED by tests ([task 1.3.5](milestones/1.3-core-simulation-engine.md#135--system-registration-and-scheduling)). `TickExecutor` runs every system of a frozen schedule exactly once per tick, in that order: IMPLEMENTED and VERIFIED by tests ([task 1.3.6](milestones/1.3-core-simulation-engine.md#136--synchronous-fixed-tick-execution)). |
| FR-TIME-008 | The tick count is the authoritative simulated time. A calendar derived from it presents 24-hour days, 30-day months and 12-month years of 360 days, with no leap years. | D-034, D-035 | CONFIRMED. IMPLEMENTED in `SimulationClock`, `SimulationCalendar` and `SimulationDateTime`, and VERIFIED by tests ([task 1.3.2](milestones/1.3-core-simulation-engine.md#132--simulation-clock-and-calendar)). Supported minutes-per-tick values [OQ-030](#open-questions) |
| FR-TIME-009 | Tick zero is Year 1, Month 1, Day 1, 00:00. | D-036 | CONFIRMED. IMPLEMENTED in `SimulationCalendar` and VERIFIED by tests ([task 1.3.2](milestones/1.3-core-simulation-engine.md#132--simulation-clock-and-calendar)). |
| FR-TIME-010 | Stopping is final. A stopped or failed simulation cannot be restarted. | D-032 | CONFIRMED. IMPLEMENTED in `EngineLifecycle`, which rejects every operation out of STOPPED and FAILED except a stop that does nothing, and VERIFIED by tests ([task 1.3.3](milestones/1.3-core-simulation-engine.md#133--engine-lifecycle-and-state-management)). |
| FR-TIME-011 | An unexpected exception during execution moves the simulation to a terminal FAILED state. The last valid snapshot stays available, and partially modified state is never published. | D-040, D-055 | CONFIRMED. The terminal FAILED state is IMPLEMENTED in `EngineLifecycle` and VERIFIED by tests ([task 1.3.3](milestones/1.3-core-simulation-engine.md#133--engine-lifecycle-and-state-management)). `TickExecutor` moves the lifecycle to FAILED when a tick throws an unexpected exception or error, runs no further systems, leaves the tick counter unchanged and rethrows the original throwable: IMPLEMENTED and VERIFIED by tests ([task 1.3.6](milestones/1.3-core-simulation-engine.md#136--synchronous-fixed-tick-execution)). The snapshots are not implemented yet (task 1.3.11). |

Detailed engine behaviour, including the lifecycle, tick sequence, pacing, commands, snapshots and shutdown, is specified in the [core simulation engine specification](systems/core-simulation-engine.md).

### Human simulation

| ID | Requirement | Decisions | Status |
|---|---|---|---|
| FR-HUMAN-001 | Every human is represented individually. | D-007 | CONFIRMED |
| FR-HUMAN-002 | Every human has a unique identity. | D-007 | CONFIRMED |
| FR-HUMAN-003 | Every human has a location in the world. | D-003, D-007 | CONFIRMED |
| FR-HUMAN-004 | Every human has physical attributes. | D-007 | CONFIRMED; attribute set [OQ-006](#open-questions) |
| FR-HUMAN-005 | Every human has biological needs: hunger, thirst, energy, shelter, temperature, hygiene and safety. | D-009 | CONFIRMED; model [OQ-007](#open-questions) |
| FR-HUMAN-006 | Health is a condition of each human, influenced by their other needs and by environmental factors. | D-009, D-024 | CONFIRMED; see [OQ-007](#open-questions) |
| FR-HUMAN-007 | Every human has an inventory. | D-014 | CONFIRMED |
| FR-HUMAN-008 | Every human has an active action state. | D-012 | CONFIRMED |
| FR-HUMAN-009 | Every human makes decisions autonomously, as specified in [Human intelligence](#human-intelligence). | D-007, D-008 | CONFIRMED |

Psychological needs and advanced social behaviour are [excluded](#explicit-exclusions).

### Human intelligence

| ID | Requirement | Decisions | Status |
|---|---|---|---|
| FR-AI-001 | Utility AI evaluates the actions available to a human. | D-008 | CONFIRMED |
| FR-AI-002 | Each available action receives a utility score based on the human's needs, attributes and circumstances and on environmental conditions. | D-008 | CONFIRMED; scoring model [OQ-008](#open-questions) |
| FR-AI-003 | Each human selects their own actions. | D-007, D-008 | CONFIRMED |
| FR-AI-004 | Player priorities may influence decisions but never guarantee compliance. | D-016 | CONFIRMED |
| FR-AI-005 | Humans perceive the world through a dedicated perception interface. In Phase 1 it provides global knowledge. | D-025 | CONFIRMED |

Local perception, memory and individual learning may be introduced later and are [excluded](#explicit-exclusions) from Phase 1.

### Actions and movement

| ID | Requirement | Decisions | Status |
|---|---|---|---|
| FR-ACT-001 | A human performs at most one primary action at a time. | D-012 | CONFIRMED |
| FR-ACT-002 | Actions take simulated time to execute. | D-012 | CONFIRMED |
| FR-ACT-003 | Action progress is tracked. | D-012 | CONFIRMED |
| FR-ACT-004 | Every action has completion, cancellation and failure conditions. | D-012 | CONFIRMED |
| FR-ACT-005 | Actions can be interrupted. | D-012 | CONFIRMED; rules [OQ-009](#open-questions) |
| FR-ACT-006 | Humans find paths across the hexagonal world with A* pathfinding. | D-011 | CONFIRMED |
| FR-ACT-007 | Movement cost depends on terrain. | D-011 | CONFIRMED |
| FR-ACT-008 | Navigation is destination-based: a human chooses a destination and pathfinding produces the route. | D-011 | CONFIRMED |

### Resources

| ID | Requirement | Decisions | Status |
|---|---|---|---|
| FR-RES-001 | Natural resources are located on tiles. | D-010 | CONFIRMED |
| FR-RES-002 | Resources have quantities and can be extracted. | D-010 | CONFIRMED |
| FR-RES-003 | Every resource is renewable or non-renewable. | D-010 | CONFIRMED |
| FR-RES-004 | Resources have maximum capacities where applicable. | D-010 | CONFIRMED |
| FR-RES-005 | Regeneration rates are configurable. | D-010, D-028 | CONFIRMED |
| FR-RES-006 | Resources can become scarce and be depleted. | D-010 | CONFIRMED |
| FR-RES-007 | Resources have basic environmental dependencies. | D-010, D-024 | CONFIRMED; model [OQ-004](#open-questions) |

Candidate resource categories are water, wild food, wood, stone and minerals. The catalogue is provisional ([OQ-004](#open-questions)).

### Production

| ID | Requirement | Decisions | Status |
|---|---|---|---|
| FR-PROD-001 | Production is defined by data-driven recipes. | D-026, D-028 | CONFIRMED |
| FR-PROD-002 | Recipes transform raw materials into usable goods. | D-026 | CONFIRMED |
| FR-PROD-003 | Production requires resources, labour and time. | D-012, D-026 | CONFIRMED |
| FR-PROD-004 | Humans can produce tools. | D-026 | CONFIRMED |
| FR-PROD-005 | Humans can construct basic shelters. | D-013, D-026 | CONFIRMED |
| FR-PROD-006 | Basic production facilities exist where recipes require them. | D-026 | CONFIRMED |

Exact recipes, production durations and agricultural mechanics are not specified yet ([OQ-005](#open-questions)).

### Settlements

| ID | Requirement | Decisions | Status |
|---|---|---|---|
| FR-SETTLE-001 | Humans can identify suitable locations to settle. | D-013 | CONFIRMED |
| FR-SETTLE-002 | Humans construct shelters autonomously. | D-013 | CONFIRMED |
| FR-SETTLE-003 | Settlements emerge from population concentration and infrastructure. They are not created directly. | D-013 | CONFIRMED |
| FR-SETTLE-004 | The criteria for recognizing a settlement are configurable. | D-013, D-028 | CONFIRMED; defaults [OQ-010](#open-questions) |
| FR-SETTLE-005 | Settlements expand organically. | D-013 | CONFIRMED |

Formal government and political administration are [excluded](#explicit-exclusions).

### Economy

| ID | Requirement | Decisions | Status |
|---|---|---|---|
| FR-ECON-001 | Humans have individual inventories and own resources. | D-014 | CONFIRMED; ownership rules [OQ-011](#open-questions) |
| FR-ECON-002 | Resources are produced and consumed. | D-014, D-026 | CONFIRMED |
| FR-ECON-003 | Humans identify their surpluses and deficits. | D-014 | CONFIRMED |
| FR-ECON-004 | Humans exchange goods through autonomous barter. | D-014 | CONFIRMED |
| FR-ECON-005 | The value a human places on a resource depends on its scarcity and on that human's needs. | D-014 | CONFIRMED; model [OQ-011](#open-questions) |
| FR-ECON-006 | Occupational specialization emerges from behaviour. It is not assigned. | D-027 | CONFIRMED; mechanism [OQ-012](#open-questions) |
| FR-ECON-007 | The simulation produces basic economic statistics. | D-014, D-029 | CONFIRMED |

Currency, banking, taxation and formal financial institutions are [excluded](#explicit-exclusions).

### Population lifecycle

| ID | Requirement | Decisions | Status |
|---|---|---|---|
| FR-POP-001 | Humans age. | D-015 | CONFIRMED |
| FR-POP-002 | Humans reproduce. | D-015 | CONFIRMED |
| FR-POP-003 | Humans pass through childhood and adulthood. | D-015 | CONFIRMED |
| FR-POP-004 | Humans die of natural causes. | D-015 | CONFIRMED |
| FR-POP-005 | Humans die when survival conditions are adverse. | D-009, D-015 | CONFIRMED |
| FR-POP-006 | The simulation tracks basic family relationships. | D-015 | CONFIRMED |
| FR-POP-007 | Population grows and declines as a result of births and deaths. | D-015 | CONFIRMED |

Lifecycle parameters are open ([OQ-013](#open-questions)). Advanced genetic inheritance, education and cultural inheritance are [excluded](#explicit-exclusions).

### Player interaction

| ID | Requirement | Decisions | Status |
|---|---|---|---|
| FR-PLAYER-001 | The player can inspect humans, tiles, settlements and economic activity. | D-016, D-029 | CONFIRMED |
| FR-PLAYER-002 | The player controls simulation execution and speed. | D-006, D-016, D-051, D-052 | CONFIRMED |
| FR-PLAYER-003 | The player can set resource-gathering priorities. | D-016 | CONFIRMED |
| FR-PLAYER-004 | The player can encourage particular occupations. | D-016, D-027 | CONFIRMED |
| FR-PLAYER-005 | The player can designate preferred development and construction locations. | D-016 | CONFIRMED |
| FR-PLAYER-006 | The player influences human decisions through priorities and incentives. | D-016 | CONFIRMED; mechanics [OQ-016](#open-questions) |
| FR-PLAYER-007 | During normal gameplay the player cannot directly override an individual human's decisions. | D-016 | CONFIRMED |
| FR-PLAYER-008 | The CLI provides the commands start, pause, resume, stop, step, speed, status, time, tick, metrics, help and exit. | D-001, D-006, D-068, D-069 | CONFIRMED; argument syntax and output format [OQ-017](#open-questions) |

All player interaction in Phase 1 goes through the CLI (D-001). The engine-control commands are FR-PLAYER-008. The remaining commands and the output format are open ([OQ-017](#open-questions)).

### Persistence

| ID | Requirement | Decisions | Status |
|---|---|---|---|
| FR-PERSIST-001 | Active simulation state is held in memory. | D-021 | CONFIRMED |
| FR-PERSIST-002 | Simulations are saved as local JSON files. | D-021 | CONFIRMED |
| FR-PERSIST-003 | A saved simulation can be restored. | D-021 | CONFIRMED |
| FR-PERSIST-004 | Save formats are versioned. | D-021 | CONFIRMED; policy [OQ-018](#open-questions) |
| FR-PERSIST-005 | A save preserves simulation time, entity state, resources, active actions, player priorities and the relevant random generator state. | D-005, D-021 | CONFIRMED; generator state [OQ-019](#open-questions) |

The persistence implementation is independent of the simulation engine ([NFR-ARCH-006](#non-functional-requirements)).

### Observability

| ID | Requirement | Decisions | Status |
|---|---|---|---|
| FR-OBS-001 | The application produces structured logs. | D-029 | CONFIRMED. Plain-text logging through SLF4J and Logback is IMPLEMENTED; a structured format is not ([OQ-022](#open-questions)). |
| FR-OBS-002 | World statistics are available. | D-029 | CONFIRMED |
| FR-OBS-003 | Individual humans can be inspected. | D-029 | CONFIRMED |
| FR-OBS-004 | Tiles can be inspected. | D-029 | CONFIRMED |
| FR-OBS-005 | Settlements can be inspected. | D-029 | CONFIRMED |
| FR-OBS-006 | Economic and population statistics are available. | D-029 | CONFIRMED |
| FR-OBS-007 | Simulation events are tracked. | D-029, D-065, D-066 | CONFIRMED |
| FR-OBS-008 | AI decisions can be inspected. | D-008, D-029 | CONFIRMED |
| FR-OBS-009 | Basic performance metrics are collected. | D-029, D-067 | CONFIRMED |
| FR-OBS-010 | Event retention is configurable. | D-029, D-066 | CONFIRMED; provisional default history capacity of 1,024 events (D-066); configuration [OQ-033](#open-questions), other defaults [OQ-023](#open-questions) |
| FR-OBS-011 | Detailed debugging can be enabled selectively. | D-029 | CONFIRMED |

## Non-functional requirements

| ID | Requirement | Decisions | Status |
|---|---|---|---|
| NFR-DET-001 | Execution is deterministic where practical: the same seed, configuration and command sequence produce the same simulation state. | D-005, D-006, D-017, D-059, D-061 | CONFIRMED; required for the same implementation, configuration, seed and applied command sequence (D-061); cross-platform and cross-JDK scope [OQ-020](#open-questions) |
| NFR-DET-002 | All randomness comes from seeded random generators. Simulation logic does not depend on wall-clock time. | D-005, D-060, D-067 | CONFIRMED |
| NFR-ARCH-001 | The simulation engine is independent of its presentation layer. | D-001, D-069 | CONFIRMED |
| NFR-ARCH-002 | The simulation runs on a dedicated thread that is the single writer of world state. | D-017, D-049, D-063 | CONFIRMED |
| NFR-ARCH-003 | The CLI never mutates simulation state directly. It submits commands through a thread-safe queue, and the simulation processes them at tick boundaries. | D-001, D-017, D-039, D-041, D-043, D-045, D-046 | CONFIRMED |
| NFR-ARCH-004 | Readers outside the simulation thread see world state only through immutable or otherwise safely published read-only snapshots. | D-017, D-053, D-054, D-055, D-056 | CONFIRMED |
| NFR-ARCH-005 | Entities are composed of components, and simulation systems are separate from entity data. | D-018 | CONFIRMED. The system abstraction `SimulationSystem` is IMPLEMENTED and holds no state; systems receive their inputs through `SimulationContext` ([task 1.3.4](milestones/1.3-core-simulation-engine.md#134--simulation-context-and-system-abstraction)). Entities and components do not exist yet. |
| NFR-ARCH-006 | Persistence is independent of the simulation engine. | D-021 | CONFIRMED |
| NFR-ARCH-007 | Configuration, simulation, persistence and presentation concerns are kept separate. | D-001, D-021, D-028 | CONFIRMED |
| NFR-ARCH-008 | The design obeys the [architectural constraints](../architecture.md#architectural-constraints). | D-017, D-018, D-031, D-064, D-068 | CONFIRMED |
| NFR-ARCH-009 | Submitting a command never blocks the caller. Each command queue is bounded, and a command whose queue is full is rejected immediately. | D-043, D-044, D-046 | CONFIRMED; capacities are provisional ([Provisional parameters](#provisional-parameters)) |
| NFR-ARCH-010 | Every submitted command receives an asynchronous, structured result. A rejection carries a machine-readable reason code. Completing a result never blocks the simulation thread. | D-042, D-057, D-058 | CONFIRMED |
| NFR-ARCH-011 | Shutdown is graceful and idempotent: an active tick finishes, pending commands are resolved, and the simulation thread terminates. The caller's wait for termination is bounded. | D-047, D-070 | CONFIRMED; the timeout is provisional ([Provisional parameters](#provisional-parameters)) |
| NFR-CFG-001 | Configuration is data-driven JSON, validated when loaded. Invalid configuration stops startup with a clear error. | D-028 | CONFIRMED. IMPLEMENTED and VERIFIED for the simulation configuration. |
| NFR-SCALE-001 | World scale is configurable through the profiles in [Performance targets](#performance-targets). | D-022 | CONFIRMED |
| NFR-PERF-001 | The Standard profile is the Phase 1 performance evaluation target. | D-022 | CONFIRMED; numeric targets [OQ-024](#open-questions) |
| NFR-PERF-002 | The Stress profile is exploratory and is not required for Phase 1 completion. | D-022 | CONFIRMED |
| NFR-TECH-001 | The application is written in Java 25 and built with Maven through the Maven Wrapper as a single Maven module. | D-019, D-020 | CONFIRMED, IMPLEMENTED, VERIFIED by CI |
| NFR-TECH-002 | Phase 1 uses no database and no external game engine. | D-021 | CONFIRMED |
| NFR-TEST-001 | Behaviour is covered by comprehensive automated tests, as described in the [Testing strategy](#testing-strategy). | D-030, D-071, D-072 | CONFIRMED. Test infrastructure IMPLEMENTED ([D-072](../decisions/README.md#d-072-testing-architecture-and-tooling)) and VERIFIED by CI run 51763233423 on `8c6eb94`. Mutation testing has local results only ([testing strategy](../testing/testing-strategy.md#coverage-and-mutation)); the weekly mutation workflow has not run yet. |

## Performance targets

| Profile | Dimensions | Tiles | Initial humans | Role |
|---|---|---:|---:|---|
| Debug | 16 × 16 | 256 | 10 | Development and debugging |
| Development | 32 × 32 | 1,024 | 100 | Development and debugging |
| Standard | 128 × 128 | 16,384 | 1,000 | Phase 1 evaluation target |
| Stress | 512 × 512 | 262,144 | 10,000 | Exploratory; not required for Phase 1 completion |

These profiles are development targets, not verified performance guarantees. No benchmark has been run. These numeric targets are **TBD** ([OQ-024](#open-questions)):

- Sustained tick rate or tick duration for the Standard profile.
- Memory use.
- Save and load time.
- Reference hardware.

## Testing strategy

The canonical testing strategy is [docs/testing/testing-strategy.md](../testing/testing-strategy.md). It defines the test levels, techniques, tooling, conventions, quality gates and commands, and tracks which techniques are still DEFERRED. This section holds the requirements those tests must prove: [NFR-TEST-001](#non-functional-requirements), the state invariants below and the [acceptance criteria](#acceptance-criteria). Contributor expectations are in [CONTRIBUTING.md](../../CONTRIBUTING.md#testing-expectations).

Invariants are asserted after every tick of scenario runs and in targeted unit tests, as the systems they constrain are built.

### State invariants

| ID | Invariant |
|---|---|
| INV-001 | Resource quantities never become negative. |
| INV-002 | Entity identifiers remain unique. |
| INV-003 | Humans never occupy invalid positions. |
| INV-004 | Dead humans cannot execute actions. |
| INV-005 | Resource exchanges preserve total resource quantities, except for explicitly modelled production and consumption. |
| INV-006 | Renewable resources never exceed their configured capacities. |
| INV-007 | Simulated time does not advance while paused, except through explicit manual advancement. |
| INV-008 | Save and load preserve the required simulation state ([FR-PERSIST-005](#persistence)). |

## Acceptance criteria

**PROPOSED.** These criteria are derived from the confirmed requirements above and await approval. Where they need a number that has not been agreed, the value is TBD.

| ID | Criterion |
|---|---|
| AC-001 | Every CONFIRMED functional requirement is IMPLEMENTED and VERIFIED by automated tests, or has been re-scoped through a recorded decision. |
| AC-002 | A Standard-profile world (128 × 128, 1,000 humans) generates from a seed and runs unattended for a duration TBD while meeting performance targets TBD ([OQ-024](#open-questions)). |
| AC-003 | Two runs with the same seed, configuration and command script produce identical state after the same number of ticks. |
| AC-004 | Continuing a simulation saved at tick N and restored produces the same state as an uninterrupted run at every later tick that is compared. |
| AC-005 | Invariants INV-001 to INV-008 are enforced by automated tests. |
| AC-006 | Simulation statistics show the following, with thresholds TBD: humans meet their biological needs without player orders, settlements are recognized, barter exchanges take place, occupations specialize, and births and deaths change the population. |
| AC-007 | Scenario tests show that player priorities change the actions humans choose, without overriding individual decisions ([FR-PLAYER-007](#player-interaction)). |
| AC-008 | Through the CLI, the player can start, pause, resume, stop, advance and change the speed of the simulation, and can inspect humans, tiles, settlements, economic activity and AI decisions. |
| AC-009 | The CI workflow succeeds on the release commit. |

Milestone-level acceptance criteria for the simulation engine (`AC-ENGINE-01` to `AC-ENGINE-48`) are in the [core simulation engine specification](systems/core-simulation-engine.md#acceptance-criteria).

## Explicit exclusions

**DEFERRED.** These are outside Phase 1.

| Exclusion | Source |
|---|---|
| Psychological needs and advanced social behaviour | Phase 1 requirements (human simulation) |
| Local perception, memory and individual learning | Phase 1 requirements (human intelligence), D-025 |
| Formal government and political administration | Phase 1 requirements (settlements) |
| Currency, banking, taxation and formal financial institutions | D-014 |
| Advanced genetic inheritance, education and cultural inheritance | Phase 1 requirements (population lifecycle) |
| Parallel simulation execution | D-017; [architecture](../architecture.md#future-parallelization) |
| Full ECS storage | D-018; [architecture](../architecture.md#component-based-entity-architecture) |
| Databases | Architectural constraints |
| External game engines | Architectural constraints |
| Distributed architecture and multi-module decomposition | Architectural constraints |
| Nations and geopolitical competition | Inferred from D-002 (small autonomous civilization); part of the long-term [vision](../vision.md) |
| Presentation layers other than the CLI | Inferred from D-001 |

## Open questions

**OPEN.** This is the canonical list. Other documents refer to these identifiers.

| ID | Question | Affects |
|---|---|---|
| OQ-001 | Are hexes pointy-topped or flat-topped? How do `width × height` profile dimensions map to hex coordinates and storage? Axial coordinates are proposed but not confirmed. | FR-WORLD-001, FR-WORLD-002 |
| OQ-002 | Is the world bounded at its edges, or does it wrap? | FR-WORLD, FR-ACT-006 |
| OQ-003 | What is the terrain catalogue, which geographical properties does each tile carry, and what are the movement costs? | FR-WORLD-005, FR-WORLD-008, FR-ACT-007 |
| OQ-004 | What is the resource catalogue? Which resources are renewable, what are their capacities and regeneration models, and how do they depend on the environment? | FR-RES |
| OQ-005 | What are the production recipes, durations, tools, facilities and agricultural mechanics? | FR-PROD |
| OQ-006 | Which physical attributes does a human have? | FR-HUMAN-004 |
| OQ-007 | What are the need decay rates, thresholds and interactions? How do needs and environment affect health? Health appears in the list of biological needs but is defined as a condition; this scope treats it as a condition. | FR-HUMAN-005, FR-HUMAN-006, FR-POP-005 |
| OQ-008 | What are the Utility AI considerations, response curves and weights? Does a human choose the highest score or select by weighted random? How are ties broken, and how often are decisions re-evaluated? | FR-AI |
| OQ-009 | When can an action be interrupted, and what takes priority? | FR-ACT-005 |
| OQ-010 | What are the default criteria for site suitability, settlement recognition and expansion? | FR-SETTLE |
| OQ-011 | What are the ownership rules? How do humans find barter partners and agree on exchanges, and how is value calculated? | FR-ECON-001, FR-ECON-004, FR-ECON-005 |
| OQ-012 | How does occupational specialization emerge, and how does player encouragement affect it? | FR-ECON-006, FR-PLAYER-004 |
| OQ-013 | How long is a season? What are the age stages, lifespan and reproduction conditions, and how are family relationships represented? The day, month and year lengths are resolved by [D-035](../decisions/README.md#d-035-simulation-calendar). | FR-POP, FR-WORLD-009 |
| OQ-014 | How are temperature, precipitation, day/night and seasons modelled? | FR-WORLD-009 |
| OQ-015 | How is the initial population placed? | FR-WORLD-007 |
| OQ-016 | How are priorities and incentives represented, and how strong are they? May debug tools override individual decisions outside normal gameplay? | FR-PLAYER |
| OQ-017 | What are the player-influence and inspection commands, the argument syntax of each command, and the output format? What does the CLI do after the engine stops or fails? The engine-control command set is resolved by [FR-PLAYER-008](#player-interaction), and CLI input, output and parsing by [D-068](../decisions/README.md#d-068-cli-input-and-output) and [D-069](../decisions/README.md#d-069-cli-command-parsing). | FR-PLAYER, FR-OBS |
| OQ-018 | What are the save file schema, versioning and migration policy, save location and file naming? | FR-PERSIST |
| OQ-019 | Which random generator algorithm is used, and how is its state captured in saves? The JDK's built-in generators do not expose their internal state. A dedicated seeded random source abstraction is resolved by [D-060](../decisions/README.md#d-060-random-source). | FR-PERSIST-005, NFR-DET-002 |
| OQ-020 | Must determinism hold across platforms and JDK builds? The required scope (the same implementation, configuration, seed and applied command sequence) is resolved by [D-061](../decisions/README.md#d-061-determinism-scope), and recording each applied command with its order and tick by [D-059](../decisions/README.md#d-059-applied-command-record). Full replay is deferred (D-059). | NFR-DET-001 |
| OQ-021 | How are snapshots produced at Standard and Stress scale: a full copy per tick, incremental, or on demand? Lightweight engine metadata snapshots for Milestone 1.3 are resolved by [D-056](../decisions/README.md#d-056-initial-snapshot-content); the full-world strategy stays open until the relevant systems exist. | NFR-ARCH-004, NFR-PERF |
| OQ-022 | Which structured log format is used, and which log events are defined? | FR-OBS-001 |
| OQ-023 | Which retention settings exist beyond the event history capacity, and which metrics are collected? A bounded in-memory event history with a provisional capacity of 1,024 events is resolved by [D-066](../decisions/README.md#d-066-event-history), and engine-level and per-system metrics by [D-067](../decisions/README.md#d-067-performance-metrics). | FR-OBS-007, FR-OBS-009, FR-OBS-010 |
| OQ-024 | What are the numeric performance targets for the Standard profile, and what is the reference hardware? | NFR-PERF-001, AC-002 |
| OQ-025 | Which benchmarking tool is used? No benchmarking dependency has been approved. | Testing strategy |
| OQ-026 | Should configuration also load from the file system? Today it loads only from the classpath, so changing it requires a rebuild. | NFR-CFG-001 |
| OQ-027 | Should configuration parsing also reject numeric strings, such as `"10"` for an integer, and duplicate keys? Both are accepted today; a duplicate key keeps the last value. | NFR-CFG-001 |
| OQ-029 | Milestone 1.8 (biological needs) comes before 1.11 (dynamic environment) and 1.12 (construction), but the temperature and shelter needs depend on both. Should 1.8 implement those needs in a simplified form, or should they be completed in the later milestones? | FR-HUMAN-005, [roadmap](../roadmap.md) |
| OQ-030 | Which minutes-per-tick values does the calendar support? Must the value divide the 1,440-minute day evenly, or is any positive value accepted, with dates derived from the total elapsed minutes? At the default of 10 minutes a day is exactly 144 ticks. The calendar implemented in task 1.3.2 derives dates from the total elapsed minutes and accepts any positive value. | FR-TIME-002, FR-TIME-008 |
| OQ-031 | Which commands are accepted in each lifecycle state? The open cases are step while READY or RUNNING, shutdown before start, speed while READY or PAUSED, and redundant commands such as pause while PAUSED or resume while RUNNING: do they succeed or are they rejected? Does a failure during startup initialization end in FAILED? Does the CLI `stop` command use the shutdown signal (D-047) or a queued control command? The lifecycle operations are resolved by the [lifecycle operation rules](systems/core-simulation-engine.md#lifecycle-operation-rules): stop is accepted from READY, a repeated stop does nothing, and redundant start, pause and resume operations are rejected. | FR-TIME-005, FR-TIME-006, FR-TIME-010, FR-TIME-011, NFR-ARCH-011 |
| OQ-032 | Which runtime speed values are allowed? Only whole ticks per second, as `ticksPerSecond` accepts today, or fractional rates as well? Is there a maximum, or an unpaced mode that runs as fast as possible? | FR-TIME-003, FR-PLAYER-002 |
| OQ-033 | Which provisional engine defaults become JSON configuration, and in which milestone: the queue capacities, the per-boundary command limits, the event history capacity and the termination wait? FR-OBS-010 already requires event retention to be configurable. Where does the random seed come from in Milestone 1.3? | NFR-CFG-001, FR-OBS-010, NFR-DET-002 |

### Resolved questions

| ID | Question | Resolution | Decision |
|---|---|---|---|
| OQ-028 | Is stopping final, or can a stopped simulation be restarted? What happens when a tick takes longer than its real-time budget? | Stopping is final: stopped and failed engines cannot restart. An overrunning tick is never skipped or merged, pacing neither catches up nor accumulates timing debt, and overruns are recorded. | [D-032](../decisions/README.md#d-032-engine-lifecycle), [D-033](../decisions/README.md#d-033-tick-pacing) |

## Provisional parameters

These values need calibration once the systems that use them exist. A current value of TBD means no value has been set yet.

| Parameter | Current value | Status | Reference |
|---|---|---|---|
| Simulated minutes per tick | 10 | CONFIRMED (D-023); IMPLEMENTED as the default in `src/main/resources/config/simulation.json`; constant for an engine instance (D-052) | FR-TIME-002, OQ-030 |
| Real-time execution speed (`ticksPerSecond`) | 1 | IMPLEMENTED default; calibration TBD; changeable at runtime (D-052) | FR-TIME-003, OQ-032 |
| Ticks per simulated day | 144 | CONFIRMED at the default configuration: 10 minutes per tick and a 24-hour day (D-035) | FR-TIME-008, FR-WORLD-009 |
| Ticks per simulated month | 4,320 | CONFIRMED at the default configuration: 30 days of 144 ticks (D-035) | FR-TIME-008 |
| Ticks per simulated year | 51,840 | CONFIRMED at the default configuration: 12 months of 30 days, 360 days (D-035) | FR-TIME-008 |
| Simulation command queue capacity | 1,024 | CONFIRMED as a provisional default (D-046); calibration TBD | NFR-ARCH-009, OQ-033 |
| Control command queue capacity | 64 | CONFIRMED as a provisional default (D-046); calibration TBD | NFR-ARCH-009, OQ-033 |
| Simulation commands processed per execution boundary | 128 | CONFIRMED as a provisional default (D-046); calibration TBD | NFR-ARCH-003, OQ-033 |
| Control commands processed per execution boundary | 64 | CONFIRMED as a provisional default (D-046); calibration TBD | NFR-ARCH-003, OQ-033 |
| Engine termination wait | 10 seconds | CONFIRMED as a provisional default (D-070); calibration TBD | NFR-ARCH-011, OQ-033 |
| World profile dimensions and initial populations | See [Performance targets](#performance-targets) | CONFIRMED as development targets | NFR-SCALE-001 |
| Terrain movement costs | TBD | OPEN | OQ-003 |
| Resource capacities and regeneration rates | TBD | OPEN | OQ-004 |
| Recipe inputs, outputs and durations | TBD | OPEN | OQ-005 |
| Need decay rates, thresholds and health effects | TBD | OPEN | OQ-007 |
| Utility weights and response curves | TBD | OPEN | OQ-008 |
| Action durations | TBD | OPEN | OQ-005, OQ-009 |
| Settlement recognition thresholds | TBD | OPEN | OQ-010 |
| Valuation parameters | TBD | OPEN | OQ-011 |
| Lifecycle parameters | TBD | OPEN | OQ-013 |
| Environment parameters | TBD | OPEN | OQ-014 |
| Player influence strength | TBD | OPEN | OQ-016 |
| Event retention | 1,024 events of in-memory history | CONFIRMED as a provisional default (D-066); calibration TBD; other retention settings OPEN | FR-OBS-010, OQ-023, OQ-033 |
