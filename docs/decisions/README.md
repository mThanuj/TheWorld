# Decision register

This register is the canonical record of the architectural and product decisions for The World. The 31 decisions D-001 to D-031 were confirmed before this register was written. Milestone 1.1, scope definition, is complete. No decision dates are recorded for D-001 to D-031.

Status labels are defined in [CONTRIBUTING.md](../../CONTRIBUTING.md#documentation-status-labels). Requirements that implement each decision are in the [Phase 1 scope](../phase-1/scope.md), which this register links to instead of restating. Open questions (OQ-xxx) are tracked in the [scope's open questions](../phase-1/scope.md#open-questions).

Rationale was not recorded when D-001 to D-031 were confirmed. Every rationale in those entries begins with "Inferred:" and is a reconstruction from the [vision](../vision.md) and the other decisions, not a historical record. Implementation status reflects the repository at the time of writing. The simulation engine is not operational yet; its first building blocks are listed in the [architecture](../architecture.md#current-implemented-architecture).

Decisions D-032 to D-071 were approved by the owner on 2026-12-23, at the end of the Milestone 1.3 core simulation engine discussion. Each keeps its discussion identifier (ED-001 to ED-040) as an alias. The owner selected D-032 to D-047 (ED-001 to ED-016) individually, and approved D-048 to D-071 (ED-017 to ED-040) by adopting the recommended approaches. The options compared in that discussion and the reasons for each choice were not supplied with the approval, so these entries record their alternatives and rationale as not recorded. They can be completed if the owner supplies them. Detailed behaviour is in the [core simulation engine specification](../phase-1/systems/core-simulation-engine.md), and the implementing tasks are in the [Milestone 1.3 plan](../phase-1/milestones/1.3-core-simulation-engine.md).

D-072 was approved by the owner on 2026-12-25 with the testing architecture plan. Its alternatives and reasons are the ones discussed in that plan.

D-073 was approved by the owner on 2026-12-26 in the test layout design discussion. Its alternatives and reasons are the ones discussed there.

D-074 was approved by the owner on 2026-12-26 in the typed rejection reasons design discussion. Its alternatives and reasons are the ones discussed there.

## Summary

All decisions are **CONFIRMED**.

| ID | Topic | Selected approach | Status | Implementation |
|---|---|---|---|---|
| [D-001](#d-001-prototype-format) | Prototype format | CLI with independent simulation engine | CONFIRMED | Not implemented |
| [D-002](#d-002-simulation-scope) | Simulation scope | Small autonomous civilization | CONFIRMED | Not implemented |
| [D-003](#d-003-world-representation) | World representation | Grid-based | CONFIRMED | Not implemented |
| [D-004](#d-004-tile-geometry) | Tile geometry | Hexagonal | CONFIRMED | Not implemented |
| [D-005](#d-005-world-generation) | World generation | Seeded procedural generation | CONFIRMED | Not implemented |
| [D-006](#d-006-simulation-time) | Simulation time | Fixed-tick simulation | CONFIRMED | Not implemented |
| [D-007](#d-007-human-representation) | Human representation | Individual autonomous agents | CONFIRMED | Not implemented |
| [D-008](#d-008-human-decision-making) | Human decision-making | Utility AI | CONFIRMED | Not implemented |
| [D-009](#d-009-human-needs) | Human needs | Biological needs | CONFIRMED | Not implemented |
| [D-010](#d-010-resources) | Resources | Dynamic renewable and non-renewable resources | CONFIRMED | Not implemented |
| [D-011](#d-011-navigation) | Navigation | Destination-based A* pathfinding | CONFIRMED | Not implemented |
| [D-012](#d-012-action-execution) | Action execution | Duration-based actions | CONFIRMED | Not implemented |
| [D-013](#d-013-settlement-formation) | Settlement formation | Emergent settlements | CONFIRMED | Not implemented |
| [D-014](#d-014-economy) | Economy | Barter economy, evolving towards monetary economy in future phases | CONFIRMED | Not implemented |
| [D-015](#d-015-population-lifecycle) | Population lifecycle | Aging, reproduction and mortality | CONFIRMED | Not implemented |
| [D-016](#d-016-player-interaction) | Player interaction | Indirect influence through priorities and incentives | CONFIRMED | Not implemented |
| [D-017](#d-017-execution-architecture) | Execution architecture | Dedicated simulation thread initially, with future parallelization | CONFIRMED | Not implemented |
| [D-018](#d-018-entity-architecture) | Entity architecture | Component-based composition | CONFIRMED | Not implemented |
| [D-019](#d-019-programming-language) | Programming language | Java | CONFIRMED | IMPLEMENTED and VERIFIED by CI |
| [D-020](#d-020-build-system) | Build system | Maven | CONFIRMED | IMPLEMENTED and VERIFIED by CI |
| [D-021](#d-021-persistence) | Persistence | Local JSON files | CONFIRMED | Jackson is present; persistence is not implemented |
| [D-022](#d-022-world-scale) | World scale | Configurable medium-scale simulation | CONFIRMED | Not implemented |
| [D-023](#d-023-simulation-time-scale) | Simulation time scale | 10 simulated minutes per tick | CONFIRMED | IMPLEMENTED only as the `minutesPerTick: 10` configuration default, validated and VERIFIED by tests; no tick engine exists |
| [D-024](#d-024-environment) | Environment | Dynamic environmental simulation | CONFIRMED | Not implemented |
| [D-025](#d-025-human-perception) | Human perception | Global knowledge through a perception interface | CONFIRMED | Not implemented |
| [D-026](#d-026-production) | Production | Data-driven recipe-based production | CONFIRMED | Not implemented |
| [D-027](#d-027-occupations) | Occupations | Emergent occupational specialization | CONFIRMED | Not implemented |
| [D-028](#d-028-configuration) | Configuration | Data-driven JSON configuration | CONFIRMED | IMPLEMENTED for the simulation configuration; VERIFIED by `ConfigLoaderIT` and `SimulationConfigTest` |
| [D-029](#d-029-observability) | Observability | Structured logging, inspection, events and metrics | CONFIRMED | Partially IMPLEMENTED: plain-text SLF4J and Logback logging only |
| [D-030](#d-030-testing) | Testing | Comprehensive automated testing | CONFIRMED | Test levels, tooling and gates IMPLEMENTED ([D-072](#d-072-testing-architecture-and-tooling)); coverage of systems not yet built is pending |
| [D-031](#d-031-development-methodology) | Development methodology | Incremental simulation development | CONFIRMED | Process decision, applied through the [roadmap](../roadmap.md) |
| [D-032](#d-032-engine-lifecycle) | Engine lifecycle | Single engine lifecycle; stopped and failed engines cannot restart | CONFIRMED | Lifecycle states and transitions IMPLEMENTED and VERIFIED (task 1.3.3); `SimulationEngine` owns a lifecycle (increment 1.3.7.3), and `start()` moves it from READY to RUNNING (increment 1.3.7.4); the engine exposes no other lifecycle operation yet |
| [D-033](#d-033-tick-pacing) | Tick pacing | Fixed-rate pacing without catch-up or timing debt; overruns recorded | CONFIRMED | Pacing arithmetic IMPLEMENTED in `TickPacer` (increment 1.3.7.2) and VERIFIED by tests in CI; no engine applies it yet, and overrun metrics are not implemented |
| [D-034](#d-034-tick-counter-and-calendar-separation) | Tick counter and calendar separation | Authoritative `long` tick counter with a separate calendar abstraction | CONFIRMED | IMPLEMENTED and VERIFIED (task 1.3.2) |
| [D-035](#d-035-simulation-calendar) | Simulation calendar | 24-hour days, 30-day months, 12-month years of 360 days, no leap years | CONFIRMED | IMPLEMENTED and VERIFIED (task 1.3.2) |
| [D-036](#d-036-calendar-epoch) | Calendar epoch | Year 1, Month 1, Day 1, 00:00 at tick zero | CONFIRMED | IMPLEMENTED and VERIFIED (task 1.3.2) |
| [D-037](#d-037-simulation-system-abstraction) | Simulation system abstraction | Context-based systems through `SimulationContext` | CONFIRMED | `SimulationSystem` and `SimulationContext` IMPLEMENTED (task 1.3.4); `SimulationContext` VERIFIED; systems executed with a shared context by `TickExecutor`, IMPLEMENTED and VERIFIED (task 1.3.6) |
| [D-038](#d-038-system-execution-order) | System execution order | Sequential, in registration order; unique identifiers; schedule immutable after startup | CONFIRMED | Registration order, unique identifiers and freezing IMPLEMENTED and VERIFIED in `SystemSchedule` (task 1.3.5); sequential execution in that order IMPLEMENTED and VERIFIED in `TickExecutor` (task 1.3.6); freezing at startup IMPLEMENTED in `SimulationEngine.start()` and VERIFIED (increment 1.3.7.4) |
| [D-039](#d-039-tick-execution-sequence) | Tick execution sequence | Commands, systems, clock advance, snapshot, pacing | CONFIRMED | System execution and the clock advance after success IMPLEMENTED and VERIFIED in `TickExecutor` (task 1.3.6); commands, snapshot and pacing not implemented |
| [D-040](#d-040-tick-failure-handling) | Tick failure handling | Fail fast into a terminal FAILED state; no rollback in Phase 1 | CONFIRMED | Fail fast into FAILED without rollback IMPLEMENTED and VERIFIED in `TickExecutor` (task 1.3.6); snapshot preservation not implemented |
| [D-041](#d-041-command-representation) | Command representation | Immutable typed records implementing `SimulationCommand` | CONFIRMED | Not implemented |
| [D-042](#d-042-command-acknowledgement) | Command acknowledgement | Asynchronous `CompletableFuture` with structured results | CONFIRMED | Not implemented |
| [D-043](#d-043-command-queue-implementation) | Command queue implementation | `LinkedBlockingQueue` | CONFIRMED | Not implemented |
| [D-044](#d-044-command-queue-bounds) | Command queue bounds | Bounded queues; non-blocking submission; immediate rejection when full | CONFIRMED | Not implemented |
| [D-045](#d-045-control-and-simulation-queues) | Control and simulation queues | Separate queues, FIFO within each, control first | CONFIRMED | Not implemented |
| [D-046](#d-046-command-processing-limits) | Command processing limits | Fixed per-boundary limits with provisional defaults | CONFIRMED | Not implemented |
| [D-047](#d-047-shutdown-signal) | Shutdown signal | Independent, thread-safe, idempotent graceful shutdown | CONFIRMED | Not implemented |
| [D-048](#d-048-thread-coordination) | Thread coordination | `ReentrantLock` and `Condition` across queues, deadlines and shutdown | CONFIRMED | Not implemented |
| [D-049](#d-049-simulation-thread-type) | Simulation thread type | Dedicated Java platform thread initially | CONFIRMED | Not implemented |
| [D-050](#d-050-startup-and-lifecycle-ownership) | Startup and lifecycle ownership | Synchronized startup; the simulation thread owns later transitions | CONFIRMED | In part: `SimulationEngine.start()` moves READY to RUNNING and freezes the schedule under the engine's lock, IMPLEMENTED and VERIFIED by tests in CI (increment 1.3.7.4). The simulation thread, startup synchronized with its initialization, and its ownership of later transitions are not implemented |
| [D-051](#d-051-manual-stepping) | Manual stepping | Steps while paused, each one complete tick | CONFIRMED | Not implemented |
| [D-052](#d-052-runtime-speed-control) | Runtime speed control | Speed changes affect real-time pacing only | CONFIRMED | Not implemented |
| [D-053](#d-053-snapshot-representation) | Snapshot representation | Immutable records, with immutable or copied nested data | CONFIRMED | Not implemented |
| [D-054](#d-054-snapshot-publication) | Snapshot publication | `AtomicReference` | CONFIRMED | Not implemented |
| [D-055](#d-055-snapshot-publication-points) | Snapshot publication points | After successful ticks and relevant command-driven changes; failure status without partial state | CONFIRMED | Not implemented |
| [D-056](#d-056-initial-snapshot-content) | Initial snapshot content | Lightweight engine metadata | CONFIRMED | Not implemented |
| [D-057](#d-057-command-rejection-results) | Command rejection results | Structured rejections with machine-readable reason codes | CONFIRMED | Not implemented |
| [D-058](#d-058-command-result-delivery) | Command result delivery | Result completion isolated from simulation execution | CONFIRMED | Not implemented |
| [D-059](#d-059-applied-command-record) | Applied command record | Record applied command order and tick; replay deferred | CONFIRMED | Not implemented |
| [D-060](#d-060-random-source) | Random source | Dedicated seeded random source abstraction | CONFIRMED | Not implemented |
| [D-061](#d-061-determinism-scope) | Determinism scope | Same implementation, configuration, seed and applied commands | CONFIRMED | Not implemented |
| [D-062](#d-062-system-identifiers) | System identifiers | Unique stable string identifiers | CONFIRMED | `id()` IMPLEMENTED (task 1.3.4); identifier validation and uniqueness IMPLEMENTED and VERIFIED in `SystemSchedule` (task 1.3.5) |
| [D-063](#d-063-simulation-state-ownership) | Simulation state ownership | Single writer of mutable simulation state | CONFIRMED | Not implemented |
| [D-064](#d-064-dependency-wiring) | Dependency wiring | Explicit constructor injection without a DI framework | CONFIRMED | Applied in `TickExecutor` (task 1.3.6), `TickPacer` (increment 1.3.7.2) and `SimulationEngine` (increment 1.3.7.3) |
| [D-065](#d-065-simulation-events) | Simulation events | Lightweight immutable events | CONFIRMED | Not implemented |
| [D-066](#d-066-event-history) | Event history | Bounded in-memory history, provisional capacity 1,024 | CONFIRMED | Not implemented |
| [D-067](#d-067-performance-metrics) | Performance metrics | Engine-level and per-system metrics that never influence the simulation | CONFIRMED | Not implemented |
| [D-068](#d-068-cli-input-and-output) | CLI input and output | Standard Java input and output, no CLI framework | CONFIRMED | Not implemented |
| [D-069](#d-069-cli-command-parsing) | CLI command parsing | Dedicated parser separate from engine command processing | CONFIRMED | Not implemented |
| [D-070](#d-070-application-shutdown) | Application shutdown | Graceful shutdown with a bounded wait, provisional 10 seconds | CONFIRMED | Not implemented |
| [D-071](#d-071-engine-testing-approach) | Engine testing approach | Deterministic unit tests and controlled concurrency integration tests | CONFIRMED | Applied to the tests of tasks 1.3.2 to 1.3.6, including the synchronous tick tests, and of increments 1.3.7.1 and 1.3.7.2; the first concurrency integration test, `SimulationEngineStartupIT`, in increment 1.3.7.4; concurrency tests of the threaded engine pending |
| [D-072](#d-072-testing-architecture-and-tooling) | Testing architecture and tooling | Suffix-named test levels, AssertJ, seeded property checks without a library, ArchUnit, a JaCoCo gate on every build, PIT in a profile | CONFIRMED | IMPLEMENTED and VERIFIED by CI; mutation testing has local results only |
| [D-073](#d-073-test-source-layout) | Test source layout | One test source root per level plus a fixtures root, each with its own resources | CONFIRMED | IMPLEMENTED and VERIFIED by CI |
| [D-074](#d-074-typed-rejection-reasons) | Typed rejection reasons | One rejection-reason enum per enforcing class carries each message, and each reason creates its own typed exception | CONFIRMED | IMPLEMENTED and VERIFIED by CI; mutation testing has a local result only |

## Decisions

### D-001 Prototype format

**Status:** CONFIRMED

**Selected approach:** CLI with independent simulation engine

**Rationale:** Inferred: A command-line prototype keeps presentation effort small while the simulation is the focus. The [vision](../vision.md) requires the engine to stay independent of its presentation layer.

**Consequences:**

- The simulation engine has no dependency on the CLI.
- The CLI does not mutate simulation state directly. It submits commands that the engine processes at tick boundaries (see D-017).
- All Phase 1 player interaction goes through the CLI.
- The engine can be tested without a CLI.

**Future considerations:** Presentation layers other than the CLI are excluded from Phase 1 and no later layer has been recorded. The CLI command set and output format are open ([OQ-017](../phase-1/scope.md#open-questions)).

CLI command set: the engine-control commands are resolved by [FR-PLAYER-008](../phase-1/scope.md#player-interaction), CLI input and output by [D-068](#d-068-cli-input-and-output), and parsing by [D-069](#d-069-cli-command-parsing).

**Related requirements:** [NFR-ARCH-001, NFR-ARCH-003](../phase-1/scope.md#non-functional-requirements); [Player interaction](../phase-1/scope.md#player-interaction); [Explicit exclusions](../phase-1/scope.md#explicit-exclusions).

**Implementation:** Not implemented. `src/main/java/com/theworld/Main.java` loads and logs the configuration and returns. No CLI command processing exists.

### D-002 Simulation scope

**Status:** CONFIRMED

**Selected approach:** Small autonomous civilization

**Rationale:** Inferred: The long-term ambition in the [vision](../vision.md) reaches nations and geopolitics. A small civilization is the smallest scope that still exercises needs, behaviour, resources, settlements and economy.

**Consequences:**

- Phase 1 targets one small, autonomous civilization, not nations or geopolitical competition.
- Systems are limited to those the [Phase 1 objectives](../phase-1/scope.md#objectives) require.
- Nations and geopolitical competition are excluded from Phase 1.

**Future considerations:** None have been recorded beyond the long-term [vision](../vision.md). Later-phase scope is not committed here.

**Related requirements:** [Objectives](../phase-1/scope.md#objectives); [Explicit exclusions](../phase-1/scope.md#explicit-exclusions).

**Implementation:** Not implemented.

### D-003 World representation

**Status:** CONFIRMED

**Selected approach:** Grid-based

**Rationale:** Inferred: A grid gives every location a discrete address. That suits per-tile terrain and resources, tile-based pathfinding (D-011) and stable snapshots.

**Consequences:**

- The world is a set of discrete tiles that carry terrain, geographical properties and resources.
- Humans occupy tiles.
- Dimensions come from configuration (D-022).

**Future considerations:** The boundary behaviour (bounded or wrapping) is open ([OQ-002](../phase-1/scope.md#open-questions)). The terrain catalogue is open ([OQ-003](../phase-1/scope.md#open-questions)).

**Related requirements:** [World representation](../phase-1/scope.md#world-representation) (FR-WORLD-001, FR-WORLD-005); [FR-HUMAN-003](../phase-1/scope.md#human-simulation).

**Implementation:** Not implemented.

### D-004 Tile geometry

**Status:** CONFIRMED

**Selected approach:** Hexagonal

**Rationale:** Inferred: Hexagonal tiles have six equidistant neighbours, which gives uniform movement cost and distance in all directions. That helps A* pathfinding (D-011) and avoids the diagonal-distance problem of square grids.

**Consequences:**

- Each tile has six neighbours.
- Pathfinding, distance and movement cost use hexagonal geometry.
- Axial coordinates are proposed as the initial coordinate representation, but are not confirmed.

**Future considerations:** Hex orientation (pointy-topped or flat-topped), the mapping of `width × height` profile dimensions to hex coordinates, and the coordinate representation are open ([OQ-001](../phase-1/scope.md#open-questions)).

**Related requirements:** [FR-WORLD-001, FR-WORLD-002](../phase-1/scope.md#world-representation); [OQ-001](../phase-1/scope.md#open-questions).

**Implementation:** Not implemented.

### D-005 World generation

**Status:** CONFIRMED

**Selected approach:** Seeded procedural generation

**Rationale:** Inferred: Procedural generation avoids hand-authoring a world of the configured size. Seeding makes worlds reproducible, which supports the deterministic execution goal and repeatable tests.

**Consequences:**

- The same seed and configuration always produce the same world.
- Generation distributes natural resources and places the initial population.
- All randomness uses seeded generators, and simulation logic does not depend on wall-clock time.
- Saves preserve the relevant random generator state.

**Future considerations:** The generator algorithm and how its state is captured in saves are open ([OQ-019](../phase-1/scope.md#open-questions)). The initial population placement rules are open ([OQ-015](../phase-1/scope.md#open-questions)).

Random source: narrowed by [D-060](#d-060-random-source); the generator algorithm remains open.

**Related requirements:** [FR-WORLD-004, FR-WORLD-006, FR-WORLD-007](../phase-1/scope.md#world-representation); [NFR-DET-001, NFR-DET-002](../phase-1/scope.md#non-functional-requirements); [FR-PERSIST-005](../phase-1/scope.md#persistence).

**Implementation:** Not implemented.

### D-006 Simulation time

**Status:** CONFIRMED

**Selected approach:** Fixed-tick simulation

**Rationale:** Inferred: A fixed tick makes simulated time independent of real time. It permits manual single-stepping, deterministic system ordering and reproducible tests.

**Consequences:**

- The simulation advances in discrete ticks of equal simulated duration.
- Simulated time is separate from real-world time.
- Execution speed is configurable.
- The player can start, pause, resume and stop the simulation, and can advance ticks manually.
- Systems run in a deterministic order within each tick.

**Future considerations:** The semantics of stopping, and the behaviour when a tick exceeds its real-time budget, are open ([OQ-028](../phase-1/scope.md#open-questions)).

Stopping and overruns: resolved by [D-032](#d-032-engine-lifecycle) and [D-033](#d-033-tick-pacing).

**Related requirements:** [Simulation time](../phase-1/scope.md#simulation-time) (FR-TIME-001 to FR-TIME-007); [INV-007](../phase-1/scope.md#state-invariants); [FR-PLAYER-002](../phase-1/scope.md#player-interaction).

**Implementation:** Not implemented. Only the `ticksPerSecond` configuration value (default 1) exists, and nothing uses it yet. See D-023 for the tick length.

### D-007 Human representation

**Status:** CONFIRMED

**Selected approach:** Individual autonomous agents

**Rationale:** Inferred: The [vision](../vision.md) requires humans with independent needs, attributes and decision-making, and emergent behaviour from their interactions. That requires modelling each human individually instead of as an aggregate.

**Consequences:**

- Every human has a unique identity, a location, physical attributes, an inventory and an action state.
- Every human selects their own actions.
- Cost scales with the number of humans (see the [performance targets](../phase-1/scope.md#performance-targets)).

**Future considerations:** The set of physical attributes is open ([OQ-006](../phase-1/scope.md#open-questions)).

**Related requirements:** [Human simulation](../phase-1/scope.md#human-simulation) (FR-HUMAN-001 to FR-HUMAN-009); [FR-AI-003](../phase-1/scope.md#human-intelligence); [INV-002](../phase-1/scope.md#state-invariants).

**Implementation:** Not implemented.

### D-008 Human decision-making

**Status:** CONFIRMED

**Selected approach:** Utility AI

**Rationale:** Inferred: Utility scoring lets competing needs, attributes and environmental conditions shape each choice. This supports emergent behaviour without scripted behaviour trees, and lets player priorities act as weights (D-016).

**Consequences:**

- Each available action receives a utility score from the human's needs, attributes, circumstances and the environment.
- Player priorities can influence scores but never guarantee compliance.
- AI decisions must be inspectable (D-029).

**Future considerations:** Considerations, response curves, weights, selection rule, tie-breaking and re-evaluation frequency are open ([OQ-008](../phase-1/scope.md#open-questions)).

**Related requirements:** [Human intelligence](../phase-1/scope.md#human-intelligence) (FR-AI-001 to FR-AI-004); [FR-OBS-008](../phase-1/scope.md#observability).

**Implementation:** Not implemented.

### D-009 Human needs

**Status:** CONFIRMED

**Selected approach:** Biological needs

**Rationale:** Inferred: Biological needs give humans concrete reasons to act and compete for resources, which drives resource use and settlement without requiring psychological or social models in Phase 1.

**Consequences:**

- Humans have hunger, thirst, energy, shelter, temperature, hygiene and safety needs.
- Health is a condition influenced by needs and environmental factors, not a need itself.
- Adverse survival conditions can cause death (D-015).
- Psychological needs and advanced social behaviour are excluded from Phase 1.

**Future considerations:** Need decay rates, thresholds, interactions and health effects are open ([OQ-007](../phase-1/scope.md#open-questions)). The ordering of milestones 1.8, 1.11 and 1.12 relative to the temperature and shelter needs is open ([OQ-029](../phase-1/scope.md#open-questions)).

**Related requirements:** [FR-HUMAN-005, FR-HUMAN-006](../phase-1/scope.md#human-simulation); [FR-POP-005](../phase-1/scope.md#population-lifecycle); [Explicit exclusions](../phase-1/scope.md#explicit-exclusions).

**Implementation:** Not implemented.

### D-010 Resources

**Status:** CONFIRMED

**Selected approach:** Dynamic renewable and non-renewable resources

**Rationale:** Inferred: Scarcity and depletion create pressure that drives movement, barter and settlement. Distinguishing renewable from non-renewable resources makes sustainable and unsustainable use differ.

**Consequences:**

- Resources are located on tiles, have quantities and can be extracted.
- Every resource is renewable or non-renewable, with maximum capacities where applicable.
- Regeneration rates are configurable.
- Resources can become scarce or depleted and depend on the environment.
- The resource invariants INV-001, INV-005 and INV-006 must hold.

**Future considerations:** The resource catalogue, capacities, regeneration models and environmental dependencies are open ([OQ-004](../phase-1/scope.md#open-questions)).

**Related requirements:** [Resources](../phase-1/scope.md#resources) (FR-RES-001 to FR-RES-007); [FR-WORLD-006](../phase-1/scope.md#world-representation); [State invariants](../phase-1/scope.md#state-invariants).

**Implementation:** Not implemented.

### D-011 Navigation

**Status:** CONFIRMED

**Selected approach:** Destination-based A* pathfinding

**Rationale:** Inferred: A human choosing a destination and letting pathfinding produce the route separates decision-making from movement. A* is a standard fit for weighted grids such as terrain-cost hexagons.

**Consequences:**

- A human chooses a destination, and A* produces the route across the hexagonal world.
- Terrain determines accessibility and movement cost.
- Pathfinding is a cost to budget at the Standard profile scale.

**Future considerations:** The terrain catalogue and movement costs are open ([OQ-003](../phase-1/scope.md#open-questions)). The world edge behaviour is open ([OQ-002](../phase-1/scope.md#open-questions)).

**Related requirements:** [Actions and movement](../phase-1/scope.md#actions-and-movement) (FR-ACT-006 to FR-ACT-008); [FR-WORLD-008](../phase-1/scope.md#world-representation).

**Implementation:** Not implemented.

### D-012 Action execution

**Status:** CONFIRMED

**Selected approach:** Duration-based actions

**Rationale:** Inferred: Actions that take simulated time let a human be busy, make progress, be interrupted and compete for time. This also connects production and construction to labour and time.

**Consequences:**

- A human performs at most one primary action at a time.
- Actions take simulated time, and progress is tracked.
- Every action has completion, cancellation and failure conditions, and can be interrupted.
- Dead humans cannot execute actions (INV-004).
- Saves preserve active actions.

**Future considerations:** Interruption rules are open ([OQ-009](../phase-1/scope.md#open-questions)). Action durations are TBD ([OQ-005, OQ-009](../phase-1/scope.md#provisional-parameters)).

**Related requirements:** [FR-ACT-001 to FR-ACT-005](../phase-1/scope.md#actions-and-movement); [FR-HUMAN-008](../phase-1/scope.md#human-simulation); [FR-PROD-003](../phase-1/scope.md#production).

**Implementation:** Not implemented.

### D-013 Settlement formation

**Status:** CONFIRMED

**Selected approach:** Emergent settlements

**Rationale:** Inferred: The [vision](../vision.md) favours emergent behaviour from individual agents. Settlements that arise from where people build and gather, instead of being placed by the engine or the player, follow the same principle.

**Consequences:**

- Humans identify suitable locations and construct shelters autonomously.
- Settlements are recognized from population concentration and infrastructure, and expand organically. They are not created directly.
- Recognition criteria are configurable.
- Formal government and political administration are excluded from Phase 1.

**Future considerations:** Site suitability, recognition and expansion defaults are open ([OQ-010](../phase-1/scope.md#open-questions)).

**Related requirements:** [Settlements](../phase-1/scope.md#settlements) (FR-SETTLE-001 to FR-SETTLE-005); [FR-PROD-005](../phase-1/scope.md#production); [Explicit exclusions](../phase-1/scope.md#explicit-exclusions).

**Implementation:** Not implemented.

### D-014 Economy

**Status:** CONFIRMED

**Selected approach:** Barter economy, evolving towards monetary economy in future phases

**Rationale:** Inferred: Barter needs no currency, banking or institutions, so it fits a small civilization and Phase 1 scope. It leaves room for the long-term ambition of national economies described in the [vision](../vision.md).

**Consequences:**

- Humans own resources in individual inventories, identify surpluses and deficits, and exchange goods through autonomous barter.
- The value a human places on a resource depends on its scarcity and on that human's needs.
- Resource exchanges preserve total quantities, except for explicitly modelled production and consumption (INV-005).
- Currency, banking, taxation and formal financial institutions are excluded from Phase 1.
- The simulation produces basic economic statistics.

**Future considerations:** A monetary economy is stated as the direction for future phases. No design or schedule has been recorded. Ownership rules, partner discovery, exchange agreement and valuation are open ([OQ-011](../phase-1/scope.md#open-questions)).

**Related requirements:** [Economy](../phase-1/scope.md#economy) (FR-ECON-001 to FR-ECON-007); [FR-HUMAN-007](../phase-1/scope.md#human-simulation); [INV-005](../phase-1/scope.md#state-invariants); [Explicit exclusions](../phase-1/scope.md#explicit-exclusions).

**Implementation:** Not implemented.

### D-015 Population lifecycle

**Status:** CONFIRMED

**Selected approach:** Aging, reproduction and mortality

**Rationale:** Inferred: A civilization that develops over time needs population turnover. Births and deaths let the population grow, decline and respond to survival conditions (D-009).

**Consequences:**

- Humans age, pass through childhood and adulthood, reproduce and die of natural causes or adverse survival conditions.
- The simulation tracks basic family relationships.
- Population changes result from births and deaths.
- Advanced genetic inheritance, education and cultural inheritance are excluded from Phase 1.

**Future considerations:** Day, season and year lengths, age stages, lifespan, reproduction conditions and family representation are open ([OQ-013](../phase-1/scope.md#open-questions)).

Day and year lengths: resolved by [D-035](#d-035-simulation-calendar); season length remains open.

**Related requirements:** [Population lifecycle](../phase-1/scope.md#population-lifecycle) (FR-POP-001 to FR-POP-007); [INV-004](../phase-1/scope.md#state-invariants); [Explicit exclusions](../phase-1/scope.md#explicit-exclusions).

**Implementation:** Not implemented.

### D-016 Player interaction

**Status:** CONFIRMED

**Selected approach:** Indirect influence through priorities and incentives

**Rationale:** Inferred: The [vision](../vision.md) requires meaningful strategic influence without direct control of individual humans. Priorities and incentives that feed into Utility AI (D-008) provide that.

**Consequences:**

- The player can inspect the world, control simulation execution and speed, set resource-gathering priorities, encourage occupations and designate preferred development locations.
- Priorities influence human decisions but never guarantee compliance.
- During normal gameplay the player cannot directly override an individual human's decisions.
- Scenario tests must show that priorities change chosen actions without overriding individual decisions (AC-007).

**Future considerations:** The representation and strength of priorities and incentives, and whether debug tools may override decisions outside normal gameplay, are open ([OQ-016](../phase-1/scope.md#open-questions)). How player encouragement affects occupations is open ([OQ-012](../phase-1/scope.md#open-questions)).

**Related requirements:** [Player interaction](../phase-1/scope.md#player-interaction) (FR-PLAYER-001 to FR-PLAYER-007); [FR-AI-004](../phase-1/scope.md#human-intelligence); [Acceptance criteria](../phase-1/scope.md#acceptance-criteria).

**Implementation:** Not implemented.

### D-017 Execution architecture

**Status:** CONFIRMED

**Selected approach:** Dedicated simulation thread initially, with future parallelization

**Rationale:** Inferred: A single simulation thread that is the only writer of world state avoids locking and supports deterministic ordering. It also keeps the CLI responsive and avoids premature parallelization, while leaving a migration path.

**Consequences:**

- The simulation runs on a dedicated thread that is the single writer of world state.
- The CLI submits commands through a thread-safe queue, and the simulation processes them at tick boundaries.
- Readers outside the simulation thread see only immutable or safely published read-only snapshots.
- Systems run in a deterministic order within each tick.
- Parallel execution is not implemented in Phase 1, but the design must not block it.

**Future considerations:** Future parallelization is the stated direction. See the [architecture](../architecture.md#future-parallelization). Snapshot production strategy at scale is open ([OQ-021](../phase-1/scope.md#open-questions)). Stop and restart semantics are open ([OQ-028](../phase-1/scope.md#open-questions)).

Stop and restart: resolved by [D-032](#d-032-engine-lifecycle). Initial snapshot content: narrowed by [D-056](#d-056-initial-snapshot-content).

**Related requirements:** [NFR-ARCH-002 to NFR-ARCH-004](../phase-1/scope.md#non-functional-requirements); [NFR-DET-001](../phase-1/scope.md#non-functional-requirements); [FR-TIME-005, FR-TIME-007](../phase-1/scope.md#simulation-time); [Explicit exclusions](../phase-1/scope.md#explicit-exclusions).

**Implementation:** Not implemented.

### D-018 Entity architecture

**Status:** CONFIRMED

**Selected approach:** Component-based composition

**Rationale:** Inferred: Composing entities from components avoids deep inheritance hierarchies and keeps simulation systems separate from entity data. That also eases later parallel execution (D-017).

**Consequences:**

- Entities are composed of components, and simulation systems are separate from entity data.
- No extensive inheritance hierarchy is used.
- Full ECS storage is not adopted in Phase 1.

**Future considerations:** A possible migration to ECS is a stated direction. The design must preserve a migration path without implementing ECS prematurely. See the [architecture](../architecture.md#component-based-entity-architecture).

**Related requirements:** [NFR-ARCH-005](../phase-1/scope.md#non-functional-requirements); [Explicit exclusions](../phase-1/scope.md#explicit-exclusions).

**Implementation:** Not implemented.

### D-019 Programming language

**Status:** CONFIRMED

**Selected approach:** Java

**Rationale:** Inferred: Java provides a mature, statically typed platform with strong tooling and concurrency support, which suits a long-lived simulation with a dedicated simulation thread.

**Consequences:**

- The application targets Java 25, and the build uses a JDK toolchain matching `[25,26)`.
- The compiler runs with `-Xlint:all` and treats warnings as errors.

**Future considerations:** None have been recorded.

**Related requirements:** [NFR-TECH-001](../phase-1/scope.md#non-functional-requirements).

**Implementation:** IMPLEMENTED and VERIFIED by CI. `pom.xml` sets `maven.compiler.release` to 25 and configures `maven-toolchains-plugin`. The GitHub Actions workflow `.github/workflows/ci.yml` runs on Temurin Java 25, and run 51308886087 succeeded on commit `5d9da28`.

### D-020 Build system

**Status:** CONFIRMED

**Selected approach:** Maven

**Rationale:** Inferred: Maven provides conventional lifecycle, dependency management and plugin support. The Maven Wrapper pins the build tool version for every contributor and for CI.

**Consequences:**

- The project is a single Maven module built through the Maven Wrapper.
- `maven-enforcer-plugin` enforces Maven 3.9 or later, dependency convergence, no duplicate or dynamic versions, and pinned plugin versions.
- Multi-module decomposition is not used in Phase 1.

**Future considerations:** None have been recorded.

**Related requirements:** [NFR-TECH-001](../phase-1/scope.md#non-functional-requirements); [Explicit exclusions](../phase-1/scope.md#explicit-exclusions).

**Implementation:** IMPLEMENTED and VERIFIED by CI. Evidence: `pom.xml`, `mvnw`, `mvnw.cmd`, `.mvn/wrapper/maven-wrapper.properties` (Maven 3.9.11). CI runs `./mvnw -B -V verify`, and run 51308886087 succeeded on commit `5d9da28`.

### D-021 Persistence

**Status:** CONFIRMED

**Selected approach:** Local JSON files

**Rationale:** Inferred: Local JSON files are human-readable, need no database (Phase 1 uses none), and reuse the JSON tooling chosen for configuration (D-028).

**Consequences:**

- Active simulation state is held in memory.
- Simulations are saved to and restored from local JSON files, with versioned formats.
- A save preserves simulation time, entity state, resources, active actions, player priorities and the relevant random generator state.
- Persistence is independent of the simulation engine.
- Phase 1 uses no database.
- `saves/` is ignored by `.gitignore`.

**Future considerations:** The save schema, versioning and migration policy, location and naming are open ([OQ-018](../phase-1/scope.md#open-questions)). Capturing generator state is open ([OQ-019](../phase-1/scope.md#open-questions)).

**Related requirements:** [Persistence](../phase-1/scope.md#persistence) (FR-PERSIST-001 to FR-PERSIST-005); [NFR-ARCH-006, NFR-TECH-002](../phase-1/scope.md#non-functional-requirements); [INV-008](../phase-1/scope.md#state-invariants).

**Implementation:** Not implemented. Jackson Databind 3.3.1 is a dependency in `pom.xml`, but no persistence code, save format or save location exists.

### D-022 World scale

**Status:** CONFIRMED

**Selected approach:** Configurable medium-scale simulation

**Rationale:** Inferred: A configurable size lets small worlds serve debugging and tests while a medium world serves evaluation. Medium scale is large enough for emergent behaviour yet bounded for Phase 1.

**Consequences:**

- World dimensions are configurable through four profiles: Debug 16×16, Development 32×32, Standard 128×128 and Stress 512×512.
- The Standard profile (16,384 tiles, 1,000 humans) is the Phase 1 evaluation target. The Stress profile is exploratory and not required for Phase 1 completion.
- The profiles are development targets, not verified performance guarantees.

**Future considerations:** Numeric performance targets and reference hardware are TBD ([OQ-024](../phase-1/scope.md#open-questions)). Snapshot cost at scale is open ([OQ-021](../phase-1/scope.md#open-questions)).

Snapshot content: narrowed by [D-056](#d-056-initial-snapshot-content); the strategy at scale remains open.

**Related requirements:** [FR-WORLD-003](../phase-1/scope.md#world-representation); [NFR-SCALE-001, NFR-PERF-001, NFR-PERF-002](../phase-1/scope.md#non-functional-requirements); [Performance targets](../phase-1/scope.md#performance-targets).

**Implementation:** Not implemented. No world configuration exists yet.

### D-023 Simulation time scale

**Status:** CONFIRMED

**Selected approach:** 10 simulated minutes per tick

**Rationale:** Inferred: Ten minutes divides a day into 144 ticks. That gives fine enough granularity for short actions while keeping long-run simulation tractable.

**Consequences:**

- A tick represents 10 simulated minutes by default, and the value is configurable.
- A simulated day has 144 ticks (provisional).
- The configuration rejects non-positive values.

**Future considerations:** Day, season and year lengths are open ([OQ-013](../phase-1/scope.md#open-questions)).

Day and year lengths: resolved by [D-035](#d-035-simulation-calendar); season length remains open.

**Related requirements:** [FR-TIME-002](../phase-1/scope.md#simulation-time); [Provisional parameters](../phase-1/scope.md#provisional-parameters).

**Implementation:** IMPLEMENTED only as the `minutesPerTick: 10` configuration default in `src/main/resources/config/simulation.json`, validated by `SimulationConfig` and VERIFIED by `SimulationConfigTest` and `ConfigLoaderTest`. No tick engine exists.

### D-024 Environment

**Status:** CONFIRMED

**Selected approach:** Dynamic environmental simulation

**Rationale:** Inferred: A changing environment affects resources, health and decisions, so humans must adapt. This feeds the emergent behaviour described in the [vision](../vision.md).

**Consequences:**

- The environment includes simplified temperature, precipitation, day/night cycles and seasons.
- The environment affects health, resources and utility scores.
- Environmental dependencies of resources are modelled at a basic level.

**Future considerations:** The environment model is open ([OQ-014](../phase-1/scope.md#open-questions)). Resource environmental dependencies are open ([OQ-004](../phase-1/scope.md#open-questions)).

**Related requirements:** [FR-WORLD-009](../phase-1/scope.md#world-representation); [FR-HUMAN-006](../phase-1/scope.md#human-simulation); [FR-RES-007](../phase-1/scope.md#resources).

**Implementation:** Not implemented.

### D-025 Human perception

**Status:** CONFIRMED

**Selected approach:** Global knowledge through a perception interface

**Rationale:** Inferred: Global knowledge avoids modelling vision, memory and information spread in Phase 1. A dedicated perception interface keeps decision-making independent of how knowledge is obtained.

**Consequences:**

- Humans perceive the world only through a dedicated perception interface.
- In Phase 1 the interface provides global knowledge.
- Human decision-making reads the world through the interface, not through direct world access.
- Local perception, memory and individual learning are excluded from Phase 1.

**Future considerations:** Local perception, memory and individual learning may be introduced later. No design or schedule has been recorded.

**Related requirements:** [FR-AI-005](../phase-1/scope.md#human-intelligence); [Explicit exclusions](../phase-1/scope.md#explicit-exclusions).

**Implementation:** Not implemented.

### D-026 Production

**Status:** CONFIRMED

**Selected approach:** Data-driven recipe-based production

**Rationale:** Inferred: Defining recipes as data lets production rules change without code changes. It is consistent with data-driven configuration (D-028).

**Consequences:**

- Recipes transform raw materials into usable goods and require resources, labour and time.
- Humans can produce tools and construct basic shelters.
- Basic production facilities exist where recipes require them.
- Recipes are loaded from data, not hard-coded.

**Future considerations:** Recipes, durations, tools, facilities and agricultural mechanics are not specified yet ([OQ-005](../phase-1/scope.md#open-questions)).

**Related requirements:** [Production](../phase-1/scope.md#production) (FR-PROD-001 to FR-PROD-006); [FR-ECON-002](../phase-1/scope.md#economy).

**Implementation:** Not implemented.

### D-027 Occupations

**Status:** CONFIRMED

**Selected approach:** Emergent occupational specialization

**Rationale:** Inferred: Assigned occupations would contradict autonomous agents (D-007). Letting specialization arise from behaviour matches the vision of emergent behaviour.

**Consequences:**

- Occupations are not assigned. Specialization emerges from what humans do.
- The player can only encourage occupations (D-016).

**Future considerations:** The specialization mechanism and the effect of player encouragement are open ([OQ-012](../phase-1/scope.md#open-questions)).

**Related requirements:** [FR-ECON-006](../phase-1/scope.md#economy); [FR-PLAYER-004](../phase-1/scope.md#player-interaction); [AC-006](../phase-1/scope.md#acceptance-criteria).

**Implementation:** Not implemented.

### D-028 Configuration

**Status:** CONFIRMED

**Selected approach:** Data-driven JSON configuration

**Rationale:** Inferred: JSON configuration lets parameters change without code changes. It uses the same format as persistence (D-021) and is easy to validate and test.

**Consequences:**

- Configuration is JSON, validated when loaded, and invalid configuration stops startup with a clear error.
- Resource regeneration rates, settlement criteria and recipes are to be data-driven.
- `ConfigLoader` rejects unknown properties, missing creator properties, null for primitives, trailing tokens, a missing resource and a top-level JSON null. `SimulationConfig` rejects non-positive values.
- Known gaps: numeric strings such as `"10"` are accepted, and duplicate keys are accepted with the last value winning ([OQ-027](../phase-1/scope.md#open-questions)).

**Future considerations:** Loading from the file system is open ([OQ-026](../phase-1/scope.md#open-questions)). Stricter parsing is open ([OQ-027](../phase-1/scope.md#open-questions)).

**Related requirements:** [NFR-CFG-001, NFR-ARCH-007](../phase-1/scope.md#non-functional-requirements); [FR-RES-005](../phase-1/scope.md#resources); [FR-SETTLE-004](../phase-1/scope.md#settlements); [FR-PROD-001](../phase-1/scope.md#production).

**Implementation:** IMPLEMENTED for the simulation configuration (`minutesPerTick`, `ticksPerSecond`). VERIFIED by `ConfigLoaderIT` and `SimulationConfigTest`, and by CI. Evidence: `src/main/java/com/theworld/config/ConfigLoader.java`, `src/main/java/com/theworld/config/SimulationConfig.java`, `src/main/resources/config/simulation.json`. Configuration for other systems does not exist.

### D-029 Observability

**Status:** CONFIRMED

**Selected approach:** Structured logging, inspection, events and metrics

**Rationale:** Inferred: An emergent simulation is hard to understand and debug without visibility into its state and decisions. The player also needs inspection to exercise indirect control (D-016).

**Consequences:**

- The application produces structured logs, world statistics and basic performance metrics.
- Humans, tiles, settlements, economic activity and AI decisions can be inspected.
- Simulation events are tracked, with configurable retention.
- Detailed debugging can be enabled selectively.

**Future considerations:** The structured log format and events are open ([OQ-022](../phase-1/scope.md#open-questions)). Default event retention and collected metrics are open ([OQ-023](../phase-1/scope.md#open-questions)).

Event retention and metrics: narrowed by [D-066](#d-066-event-history) and [D-067](#d-067-performance-metrics).

**Related requirements:** [Observability](../phase-1/scope.md#observability) (FR-OBS-001 to FR-OBS-011); [FR-PLAYER-001](../phase-1/scope.md#player-interaction); [FR-ECON-007](../phase-1/scope.md#economy).

**Implementation:** Partially IMPLEMENTED. SLF4J 2.0.19 with Logback Classic 1.6.10 provides plain-text console and rolling-file logging (`src/main/resources/logback.xml`), and `ApplicationStartupSystemIT` checks the startup log line. Structured logging, events, metrics and inspection are not implemented.

### D-030 Testing

**Status:** CONFIRMED

**Selected approach:** Comprehensive automated testing

**Rationale:** Inferred: A deterministic simulation with many interacting systems needs automated tests to catch regressions. Seeded, fixed-tick execution (D-005, D-006) makes scenario and determinism tests possible.

**Consequences:**

- The strategy covers unit, integration, simulation scenario, determinism, state invariant and basic performance benchmark tests.
- Invariants INV-001 to INV-008 are enforced by automated tests.
- The build must pass `./mvnw verify`, and CI runs it.

**Future considerations:** The benchmarking tool is open ([OQ-025](../phase-1/scope.md#open-questions)). Numeric performance targets are TBD ([OQ-024](../phase-1/scope.md#open-questions)).

**Related requirements:** [NFR-TEST-001](../phase-1/scope.md#non-functional-requirements); [Testing strategy](../phase-1/scope.md#testing-strategy); [Acceptance criteria](../phase-1/scope.md#acceptance-criteria).

Test levels, tooling and quality gates: narrowed by [D-072](#d-072-testing-architecture-and-tooling).

**Implementation:** Test infrastructure IMPLEMENTED: the levels, tools and gates of [D-072](#d-072-testing-architecture-and-tooling), with tests in the level source roots under `src/test/` ([D-073](#d-073-test-source-layout)). Comprehensive coverage is pending, because most of the systems to test do not exist yet.

### D-031 Development methodology

**Status:** CONFIRMED

**Selected approach:** Incremental simulation development

**Rationale:** Inferred: A simulation with many interacting systems is easier to validate when each system is added in small, tested steps. It also avoids speculative abstractions and premature architecture.

**Consequences:**

- Phase 1 is delivered as ordered milestones that each add one capability (see the [roadmap](../roadmap.md#phase-1-milestones)).
- Speculative abstractions and premature parallelization, ECS, multi-module or distributed designs are avoided.
- Decisions that affect later milestones are tracked as open questions (for example [OQ-029](../phase-1/scope.md#open-questions)).

**Future considerations:** None beyond the milestone plan in the [roadmap](../roadmap.md).

**Related requirements:** [NFR-ARCH-008](../phase-1/scope.md#non-functional-requirements); [architectural constraints](../architecture.md#architectural-constraints); [OQ-029](../phase-1/scope.md#open-questions).

**Implementation:** A process decision, applied through the [roadmap](../roadmap.md). It has no source code artifact.

### D-032 Engine lifecycle

**Status:** CONFIRMED

**Recorded:** 2026-12-23

**Alias:** ED-001

**Context:** [FR-TIME-005](../phase-1/scope.md#simulation-time) requires start, pause, resume and stop. [OQ-028](../phase-1/scope.md#resolved-questions) asked whether a stopped simulation can be restarted.

**Alternatives considered:** Not recorded with the approval.

**Selected approach:** Single engine lifecycle. Stopped and failed engines cannot restart.

**Rationale:** Selected individually by the owner. The reasons were not recorded with the approval.

**Consequences:**

- The lifecycle states are READY, RUNNING, PAUSED, STOPPED and FAILED. STOPPED and FAILED are terminal.
- An engine instance runs at most once. Whether the CLI can create a new engine after a stop is open ([OQ-017](../phase-1/scope.md#open-questions)).
- Command acceptance in each state is open ([OQ-031](../phase-1/scope.md#open-questions)).

**Affected requirements:** [FR-TIME-005](../phase-1/scope.md#simulation-time); [FR-TIME-010](../phase-1/scope.md#simulation-time) (new); resolves [OQ-028](../phase-1/scope.md#resolved-questions) together with D-033.

**Future considerations:** None recorded.

**Implementation:** The lifecycle states, their transitions and the [lifecycle operation rules](../phase-1/systems/core-simulation-engine.md#lifecycle-operation-rules) are IMPLEMENTED in `src/main/java/com/theworld/simulation/engine/EngineStatus.java` and `EngineLifecycle.java` (task 1.3.3). VERIFIED by `EngineStatusTest`, `EngineLifecycleTest` and `EngineLifecyclePropertyTest` in CI run 51763233423. `src/main/java/com/theworld/simulation/engine/SimulationEngine.java` (increment 1.3.7.3) creates its own `EngineLifecycle` and reports its status, READY after construction (`SimulationEngineTest.startsReadyWithAValidConfiguration`, CI runs 51891274944 and 51896147830). Its `start()` (increment 1.3.7.4) moves the lifecycle from READY to RUNNING, and a repeated start is rejected with `CANNOT_START` without changing the state (`SimulationEngineComponentTest.startingAReadyEngineWithoutSystemsMakesItRunning` and `rejectsStartingARunningEngineAndStaysRunning`, CI run 51904617833). The engine exposes no pause, resume, stop or fail operation yet.

### D-033 Tick pacing

**Status:** CONFIRMED

**Recorded:** 2026-12-23

**Alias:** ED-002

**Context:** [FR-TIME-003](../phase-1/scope.md#simulation-time) makes execution speed configurable. [OQ-028](../phase-1/scope.md#resolved-questions) asked what happens when a tick takes longer than its real-time budget.

**Alternatives considered:** Not recorded with the approval.

**Selected approach:** Fixed-rate pacing without catch-up or accumulated timing debt. Never skip or merge ticks. Record overruns.

**Rationale:** Selected individually by the owner. The reasons were not recorded with the approval.

**Consequences:**

- At S ticks per second, ticks are paced 1/S seconds apart.
- After an overrun, the next tick starts late. No burst of catch-up ticks follows, and simulated time per tick is unchanged.
- Each overrun is recorded in the engine metrics (D-067).
- Settled by the owner on 2026-12-25 in increment 1.3.7.2. The full rules are in the [engine specification](../phase-1/systems/core-simulation-engine.md#fixed-rate-pacing-arithmetic).
  - First tick: the first tick may begin immediately.
  - Period: `Math.max(1L, 1_000_000_000L / ticksPerSecond)` nanoseconds, truncated, with a minimum of 1 ns. Every positive speed is accepted.
  - Deadlines: each tick's deadline is one period after its actual start. After an overrun the next tick may begin immediately, and is paced from its own start. A late start rebases the same way and does not change the previous tick's result. This replaces the PROPOSED formalization in which each deadline was one period after the previous deadline.
  - Exact deadline: a tick that ends exactly at its deadline is not an overrun; a tick that ends after it is.
  - Reporting: each overrun is reported when its tick ends. Persistent counts and metrics stay with D-067.

**Affected requirements:** [FR-TIME-003, FR-TIME-004](../phase-1/scope.md#simulation-time); resolves [OQ-028](../phase-1/scope.md#resolved-questions) together with D-032.

**Future considerations:** None recorded.

**Implementation:** The pacing arithmetic is IMPLEMENTED in `src/main/java/com/theworld/simulation/pacing/TickPacer.java` (increment 1.3.7.2). It reads the monotonic time source `MonotonicTimeSource`, whose adapter `SystemMonotonicTimeSource` is IMPLEMENTED in the same package (increment 1.3.7.1) and VERIFIED in CI run 51798949957. `TickPacerTest` and `TickPacerPropertyTest` passed in CI run 51813301935, and a local mutation run on 2026-12-26 killed all 23 `TickPacer` mutants. Nothing drives `TickPacer` yet: the engine and its loop, which wait for the deadline on the simulation thread (task 1.3.7), and the overrun metrics (task 1.3.12) are not implemented, so the threaded pacing is not verified.

### D-034 Tick counter and calendar separation

**Status:** CONFIRMED

**Recorded:** 2026-12-23

**Alias:** ED-003

**Context:** [FR-TIME-001](../phase-1/scope.md#simulation-time) requires fixed ticks, and [FR-TIME-004](../phase-1/scope.md#simulation-time) separates simulated time from real time. Calendar units are needed for later systems such as the environment.

**Alternatives considered:** Not recorded with the approval.

**Selected approach:** Authoritative long tick counter with a separate calendar abstraction.

**Rationale:** Selected individually by the owner. The reasons were not recorded with the approval.

**Consequences:**

- A Java `long` tick counter is the only authoritative simulated time.
- Calendar dates are derived from the counter and the minutes per tick. They are never stored or advanced separately.

**Affected requirements:** [FR-TIME-001, FR-TIME-004](../phase-1/scope.md#simulation-time); [FR-TIME-008](../phase-1/scope.md#simulation-time) (new); [FR-PERSIST-005](../phase-1/scope.md#persistence).

**Future considerations:** None recorded.

**Implementation:** IMPLEMENTED in `src/main/java/com/theworld/simulation/time/SimulationClock.java` and `SimulationCalendar.java` (task 1.3.2). The clock holds the only tick counter, a `long`, and the calendar derives dates from it without storing any time. VERIFIED by `SimulationClockTest`, `SimulationCalendarTest`, `SimulationTimeComponentTest`, `SimulationClockPropertyTest` and `SimulationCalendarPropertyTest` in CI run 51763233423.

### D-035 Simulation calendar

**Status:** CONFIRMED

**Recorded:** 2026-12-23

**Alias:** ED-004

**Context:** [OQ-013](../phase-1/scope.md#open-questions) asked how long a simulated day, season and year are. The [provisional parameters](../phase-1/scope.md#provisional-parameters) already assumed a 24-hour day of 144 ticks.

**Alternatives considered:** Not recorded with the approval.

**Selected approach:** Simplified calendar containing 24-hour days, 30-day months, 12-month years, 360-day years and no leap years.

**Rationale:** Selected individually by the owner. The reasons were not recorded with the approval.

**Consequences:**

- At the default of 10 minutes per tick, a day is 144 ticks, a month 4,320 ticks and a year 51,840 ticks.
- Seasons are not defined by this decision ([OQ-013](../phase-1/scope.md#open-questions)).

**Affected requirements:** [FR-TIME-008](../phase-1/scope.md#simulation-time) (new); [FR-WORLD-009](../phase-1/scope.md#world-representation); [Provisional parameters](../phase-1/scope.md#provisional-parameters); narrows [OQ-013](../phase-1/scope.md#open-questions).

**Future considerations:** Calendar support for minutes-per-tick values other than the default is open ([OQ-030](../phase-1/scope.md#open-questions)).

**Implementation:** IMPLEMENTED in `src/main/java/com/theworld/simulation/time/SimulationCalendar.java` and `SimulationDateTime.java` (task 1.3.2). VERIFIED by `SimulationCalendarTest`, `SimulationDateTimeTest`, `SimulationCalendarPropertyTest` and `SimulationTimeComponentTest` in CI run 51763233423.

### D-036 Calendar epoch

**Status:** CONFIRMED

**Recorded:** 2026-12-23

**Alias:** ED-005

**Context:** The calendar needs a fixed origin for tick zero.

**Alternatives considered:** Not recorded with the approval.

**Selected approach:** Fixed epoch of Year 1, Month 1, Day 1, 00:00 at tick zero.

**Rationale:** Selected individually by the owner. The reasons were not recorded with the approval.

**Consequences:**

- Years, months and days are numbered from 1. Hours and minutes start at 00:00.
- The first tick executes at the epoch and advances the counter to 1.

**Affected requirements:** [FR-TIME-009](../phase-1/scope.md#simulation-time) (new).

**Future considerations:** None recorded.

**Implementation:** IMPLEMENTED in `src/main/java/com/theworld/simulation/time/SimulationCalendar.java` (task 1.3.2). VERIFIED by the elapsed-minute 0 row of `SimulationCalendarTest.convertsElapsedMinutesToDateTime` in CI run 51763233423.

### D-037 Simulation system abstraction

**Status:** CONFIRMED

**Recorded:** 2026-12-23

**Alias:** ED-006

**Context:** [NFR-ARCH-005](../phase-1/scope.md#non-functional-requirements) keeps simulation systems separate from entity data. Systems need a defined way to reach engine services during a tick.

**Alternatives considered:** Not recorded with the approval.

**Selected approach:** Context-based simulation system abstraction through SimulationContext.

**Rationale:** Selected individually by the owner. The reasons were not recorded with the approval.

**Consequences:**

- Each system executes with a `SimulationContext` supplied by the engine.
- The contents of the context are defined in task 1.3.4 and are provisional until then.

**Affected requirements:** [NFR-ARCH-005](../phase-1/scope.md#non-functional-requirements); [FR-TIME-007](../phase-1/scope.md#simulation-time).

**Future considerations:** None recorded.

**Implementation:** IMPLEMENTED in `src/main/java/com/theworld/simulation/engine/SimulationSystem.java` and `SimulationContext.java` (task 1.3.4). `SimulationSystem` declares `String id()` and `void execute(SimulationContext)`. `SimulationContext` holds the completed ticks, elapsed minutes, minutes per tick and calendar date-time, and is VERIFIED by `SimulationContextTest` and `SimulationContextPropertyTest`. `SimulationSystemComponentTest` shows a test system implementing the interface and receiving a context. All of these passed in CI run 51776156017. `SystemSchedule` registers systems (task 1.3.5), and `TickExecutor` runs each one once per tick with a single shared context (task 1.3.6, [Synchronous tick execution](../phase-1/systems/core-simulation-engine.md#synchronous-tick-execution)), VERIFIED in CI run 51793661598.

### D-038 System execution order

**Status:** CONFIRMED

**Recorded:** 2026-12-23

**Alias:** ED-007

**Context:** [FR-TIME-007](../phase-1/scope.md#simulation-time) requires a deterministic system order within each tick.

**Alternatives considered:** Not recorded with the approval.

**Selected approach:** Sequential execution in registration order. Unique system identifiers. Schedule immutable after startup.

**Rationale:** Selected individually by the owner. The reasons were not recorded with the approval.

**Consequences:**

- The registration order is the execution order.
- Registering a duplicate identifier fails, and so does any registration after startup.
- Systems never run in parallel (D-017).

**Affected requirements:** [FR-TIME-007](../phase-1/scope.md#simulation-time); [NFR-DET-001](../phase-1/scope.md#non-functional-requirements).

**Future considerations:** None recorded.

**Implementation:** IMPLEMENTED in part in `src/main/java/com/theworld/simulation/engine/SystemSchedule.java` (task 1.3.5). The schedule keeps systems in registration order, rejects a duplicate identifier with `IllegalArgumentException`, and rejects every registration with `IllegalStateException` once `freeze()` has been called ([System registration](../phase-1/systems/core-simulation-engine.md#system-registration)). VERIFIED by `SystemScheduleTest` and `SystemSchedulePropertyTest` in CI run 51781189762. `src/main/java/com/theworld/simulation/engine/TickExecutor.java` runs the systems of a frozen schedule sequentially, once per tick, in that order (task 1.3.6, [Synchronous tick execution](../phase-1/systems/core-simulation-engine.md#synchronous-tick-execution)), VERIFIED by the `TickExecutor` tests in CI run 51793661598. `src/main/java/com/theworld/simulation/engine/SimulationEngine.java` freezes the schedule permanently at startup (increment 1.3.7.4), and every registration through the engine after startup is rejected with `FROZEN` (`SimulationEngineComponentTest.rejectsEveryRegistrationAfterStartupAsFrozenAndStaysRunning` and `SimulationEngineStartupIT.registrationsRacingStartupEitherCompleteBeforeItOrAreRejectedAsFrozen`, CI run 51904617833). `TickExecutor` requires a frozen schedule but does not freeze it.

### D-039 Tick execution sequence

**Status:** CONFIRMED

**Recorded:** 2026-12-23

**Alias:** ED-008

**Context:** [NFR-ARCH-003](../phase-1/scope.md#non-functional-requirements) requires commands to be processed at tick boundaries. The architecture proposed a tick sequence.

**Alternatives considered:** Not recorded with the approval.

**Selected approach:** Process commands, execute systems, advance clock after successful execution, publish snapshot and apply pacing.

**Rationale:** Selected individually by the owner. The reasons were not recorded with the approval.

**Consequences:**

- Systems in a tick observe the tick value from before the advance.
- The clock advances only after every system has succeeded.
- Command processing is an engine step before the systems, not a registered system.

**Affected requirements:** [FR-TIME-001](../phase-1/scope.md#simulation-time); [NFR-ARCH-003, NFR-ARCH-004](../phase-1/scope.md#non-functional-requirements).

**Future considerations:** None recorded.

**Implementation:** IMPLEMENTED in part in `src/main/java/com/theworld/simulation/engine/TickExecutor.java` (task 1.3.6, [Synchronous tick execution](../phase-1/systems/core-simulation-engine.md#synchronous-tick-execution)). One synchronous tick runs every system with a context built from the clock before the advance, then advances the clock once, only after the last system has returned. VERIFIED by `TickExecutorTest`, `TickExecutorComponentTest` and `TickExecutorPropertyTest` in CI run 51793661598. Not implemented yet: command processing before the systems (task 1.3.8), snapshot publication (task 1.3.11) and pacing (task 1.3.7).

### D-040 Tick failure handling

**Status:** CONFIRMED

**Recorded:** 2026-12-23

**Alias:** ED-009

**Context:** An unexpected exception during a tick can leave simulation state partially updated. No failure behaviour had been defined.

**Alternatives considered:** Not recorded with the approval.

**Selected approach:** Fail fast on unexpected exceptions. Introduce terminal FAILED lifecycle state. Preserve the last valid snapshot. No transactional rollback during Phase 1.

**Rationale:** Selected individually by the owner. The reasons were not recorded with the approval.

**Consequences:**

- FAILED joins the lifecycle as a terminal state (D-032).
- The remaining systems in the tick do not run, and the clock does not advance.
- Readers keep the last valid snapshot, and a failure status is published (D-055). Partially modified state is not rolled back, so a FAILED engine runs no further ticks.

**Affected requirements:** [FR-TIME-010, FR-TIME-011](../phase-1/scope.md#simulation-time) (new); [NFR-ARCH-004](../phase-1/scope.md#non-functional-requirements).

**Future considerations:** Rollback is excluded during Phase 1. No later direction is recorded.

**Implementation:** IMPLEMENTED in part in `src/main/java/com/theworld/simulation/engine/TickExecutor.java` (task 1.3.6, [Synchronous tick execution](../phase-1/systems/core-simulation-engine.md#synchronous-tick-execution)). A `RuntimeException` or `Error` thrown while the tick reads the clock, builds its context, runs the systems or advances the clock moves the lifecycle to FAILED, stops the tick and is rethrown unchanged. The tick counter does not advance, completed ticks are kept, nothing is rolled back, and a FAILED engine runs no further ticks. No failure cause is stored. VERIFIED by `TickExecutorTest`, `TickExecutorComponentTest`, `TickExecutorPropertyTest` and `TickExecutorClockOverflowComponentTest` in CI run 51793661598. Not implemented yet: preserving the last valid snapshot and publishing the failure status (task 1.3.11).

### D-041 Command representation

**Status:** CONFIRMED

**Recorded:** 2026-12-23

**Alias:** ED-010

**Context:** [NFR-ARCH-003](../phase-1/scope.md#non-functional-requirements) requires commands submitted through a queue. The architecture proposed immutable command records.

**Alternatives considered:** Not recorded with the approval.

**Selected approach:** Immutable typed command records implementing a common SimulationCommand interface. Structural validation in constructors and contextual validation in the processor.

**Rationale:** Selected individually by the owner. The reasons were not recorded with the approval.

**Consequences:**

- A command with structurally invalid arguments cannot be constructed.
- Validation that depends on the current state happens in the command processor on the simulation thread, and produces a rejection result (D-057).
- Whether `SimulationCommand` is sealed is decided in task 1.3.8.

**Affected requirements:** [NFR-ARCH-003](../phase-1/scope.md#non-functional-requirements).

**Future considerations:** None recorded.

**Implementation:** Not implemented. Planned in task 1.3.8.

### D-042 Command acknowledgement

**Status:** CONFIRMED

**Recorded:** 2026-12-23

**Alias:** ED-011

**Context:** Callers on other threads need each command's outcome without blocking the simulation thread.

**Alternatives considered:** Not recorded with the approval.

**Selected approach:** Asynchronous command acknowledgement using CompletableFuture and structured command results.

**Rationale:** Selected individually by the owner. The reasons were not recorded with the approval.

**Consequences:**

- Submitting a command returns a `CompletableFuture` of a structured result.
- The completion of results is isolated from simulation execution (D-058).

**Affected requirements:** [NFR-ARCH-010](../phase-1/scope.md#non-functional-requirements) (new).

**Future considerations:** None recorded.

**Implementation:** Not implemented. Planned in task 1.3.8.

### D-043 Command queue implementation

**Status:** CONFIRMED

**Recorded:** 2026-12-23

**Alias:** ED-012

**Context:** [NFR-ARCH-003](../phase-1/scope.md#non-functional-requirements) requires a thread-safe queue. The architecture proposed a `java.util.concurrent` queue without naming one.

**Alternatives considered:** Not recorded with the approval.

**Selected approach:** LinkedBlockingQueue for command storage.

**Rationale:** Selected individually by the owner. The reasons were not recorded with the approval.

**Consequences:**

- Each command queue (D-045) is a bounded `LinkedBlockingQueue` (D-044).

**Affected requirements:** [NFR-ARCH-003](../phase-1/scope.md#non-functional-requirements); [NFR-ARCH-009](../phase-1/scope.md#non-functional-requirements) (new).

**Future considerations:** None recorded.

**Implementation:** Not implemented. Planned in task 1.3.8.

### D-044 Command queue bounds

**Status:** CONFIRMED

**Recorded:** 2026-12-23

**Alias:** ED-013

**Context:** An unbounded queue can grow without limit, and a blocking submission would stall the caller.

**Alternatives considered:** Not recorded with the approval.

**Selected approach:** Bounded command queues with non-blocking submission and immediate rejection when full.

**Rationale:** Selected individually by the owner. The reasons were not recorded with the approval.

**Consequences:**

- When a queue is full, the command's future completes at once with a rejection and a reason code (D-057).
- The capacities are provisional defaults (D-046, [provisional parameters](../phase-1/scope.md#provisional-parameters)).

**Affected requirements:** [NFR-ARCH-009](../phase-1/scope.md#non-functional-requirements) (new).

**Future considerations:** None recorded.

**Implementation:** Not implemented. Planned in task 1.3.8.

### D-045 Control and simulation queues

**Status:** CONFIRMED

**Recorded:** 2026-12-23

**Alias:** ED-014

**Context:** The architecture proposed one queue for control commands, such as pause and step, and for simulation commands, such as player influence.

**Alternatives considered:** Not recorded with the approval.

**Selected approach:** Separate control and simulation command queues. FIFO within each queue. Control commands receive priority.

**Rationale:** Selected individually by the owner. The reasons were not recorded with the approval.

**Consequences:**

- Commands from each queue are processed in submission order.
- At each execution boundary, pending control commands are processed before simulation commands.

**Affected requirements:** [NFR-ARCH-003](../phase-1/scope.md#non-functional-requirements).

**Future considerations:** None recorded.

**Implementation:** Not implemented. Planned in task 1.3.8.

### D-046 Command processing limits

**Status:** CONFIRMED

**Recorded:** 2026-12-23

**Alias:** ED-015

**Context:** Processing every pending command at a boundary would make the work per tick unbounded.

**Alternatives considered:** Not recorded with the approval.

**Selected approach:** Fixed command-processing limits per execution boundary. Initial defaults: simulation queue capacity 1024, control queue capacity 64, simulation command limit 128 and control command limit 64.

**Rationale:** Selected individually by the owner. The reasons were not recorded with the approval.

**Consequences:**

- The four values are provisional defaults, recorded in the [provisional parameters](../phase-1/scope.md#provisional-parameters).
- Commands beyond a limit stay queued, in order, for the next boundary.
- Whether these values become JSON configuration is open ([OQ-033](../phase-1/scope.md#open-questions)).

**Affected requirements:** [NFR-ARCH-003](../phase-1/scope.md#non-functional-requirements); [NFR-ARCH-009](../phase-1/scope.md#non-functional-requirements) (new).

**Future considerations:** None recorded.

**Implementation:** Not implemented. Planned in task 1.3.8.

### D-047 Shutdown signal

**Status:** CONFIRMED

**Recorded:** 2026-12-23

**Alias:** ED-016

**Context:** [FR-TIME-005](../phase-1/scope.md#simulation-time) requires stopping, and callers on other threads may hold futures for pending commands (D-042).

**Alternatives considered:** Not recorded with the approval.

**Selected approach:** Independent, thread-safe, idempotent shutdown signal. Gracefully finish an active tick, resolve pending commands and terminate.

**Rationale:** Selected individually by the owner. The reasons were not recorded with the approval.

**Consequences:**

- Shutdown is signalled independently of the command queues.
- An active tick finishes. The futures of pending commands are completed, and then the simulation thread terminates.
- Repeated or concurrent signals have the effect of one.
- Whether the CLI `stop` command uses this signal, and shutdown before start, are open ([OQ-031](../phase-1/scope.md#open-questions)).

**Affected requirements:** [FR-TIME-005](../phase-1/scope.md#simulation-time); [NFR-ARCH-011](../phase-1/scope.md#non-functional-requirements) (new).

**Future considerations:** None recorded.

**Implementation:** Not implemented. Planned in task 1.3.9.

### D-048 Thread coordination

**Status:** CONFIRMED

**Recorded:** 2026-12-23

**Alias:** ED-017

**Context:** The simulation thread must wait for commands in two queues (D-045), for its pacing deadline (D-033) and for shutdown (D-047) at the same time.

**Alternatives considered:** Not recorded with the approval.

**Selected approach:** ReentrantLock and Condition for coordinating waiting across both queues, pacing deadlines and shutdown. Prevent lost notifications and spurious-wakeup errors. Do not hold the coordination lock while executing systems or completing futures.

**Rationale:** Recommendation accepted. The recommendation's rationale was not recorded with the approval.

**Consequences:**

- A submission or shutdown signal that arrives just before the thread starts waiting still wakes it.
- Every wake-up re-checks the conditions.
- Systems execute, and futures complete, outside the lock.

**Affected requirements:** [NFR-ARCH-002](../phase-1/scope.md#non-functional-requirements).

**Future considerations:** None recorded.

**Implementation:** Not implemented. Planned in task 1.3.9.

### D-049 Simulation thread type

**Status:** CONFIRMED

**Recorded:** 2026-12-23

**Alias:** ED-018

**Context:** D-017 requires a dedicated simulation thread initially, without choosing the kind of thread.

**Alternatives considered:** Not recorded with the approval.

**Selected approach:** Dedicated Java platform thread initially.

**Rationale:** Recommendation accepted. The recommendation's rationale was not recorded with the approval.

**Consequences:**

- The simulation runs on one platform thread, not a virtual thread or a pool.

**Affected requirements:** [NFR-ARCH-002](../phase-1/scope.md#non-functional-requirements).

**Future considerations:** The approval says "initially". No later direction is recorded.

**Implementation:** Not implemented. Planned in task 1.3.7.

### D-050 Startup and lifecycle ownership

**Status:** CONFIRMED

**Recorded:** 2026-12-23

**Alias:** ED-019

**Context:** Lifecycle changes requested from other threads could race with the simulation thread ([NFR-ARCH-002](../phase-1/scope.md#non-functional-requirements)).

**Alternatives considered:** Not recorded with the approval.

**Selected approach:** Synchronized startup and initialization. The simulation thread owns lifecycle transitions after startup.

**Rationale:** Recommendation accepted. The recommendation's rationale was not recorded with the approval.

**Consequences:**

- Starting the engine is synchronized with the simulation thread's initialization.
- After startup, only the simulation thread changes the lifecycle state.
- The outcome of a failure during initialization is open ([OQ-031](../phase-1/scope.md#open-questions)).

**Affected requirements:** [FR-TIME-005](../phase-1/scope.md#simulation-time); [NFR-ARCH-002](../phase-1/scope.md#non-functional-requirements).

**Future considerations:** None recorded.

**Implementation:** IMPLEMENTED in part in `src/main/java/com/theworld/simulation/engine/SimulationEngine.java` (increment 1.3.7.4). `start()` moves the lifecycle from READY to RUNNING and freezes the schedule while holding a `ReentrantLock` that `status()` and `registerSystem` also hold, so concurrent starts have exactly one success and startup never overlaps a registration ([Startup](../phase-1/systems/core-simulation-engine.md#startup)). That transition is VERIFIED by `SimulationEngineComponentTest` and `SimulationEngineStartupIT` in CI run 51904617833. Not implemented: the simulation thread (increment 1.3.7.5), startup synchronized with its initialization, and its ownership of the lifecycle after startup. Startup runs entirely on the calling thread, so AC-ENGINE-06 is not verified. Task 1.3.3 delivered the lifecycle state without thread ownership.

### D-051 Manual stepping

**Status:** CONFIRMED

**Recorded:** 2026-12-23

**Alias:** ED-020

**Context:** [FR-TIME-006](../phase-1/scope.md#simulation-time) requires manual advancement one tick at a time, and [INV-007](../phase-1/scope.md#state-invariants) allows time to advance while paused only through it.

**Alternatives considered:** Not recorded with the approval.

**Selected approach:** Manual stepping is allowed while paused. Each accepted step executes one complete tick through the normal tick-execution mechanism.

**Rationale:** Recommendation accepted. The recommendation's rationale was not recorded with the approval.

**Consequences:**

- A step runs the same sequence as a running tick (D-039).
- Whether step is accepted in other states is open ([OQ-031](../phase-1/scope.md#open-questions)).

**Affected requirements:** [FR-TIME-006](../phase-1/scope.md#simulation-time); [INV-007](../phase-1/scope.md#state-invariants).

**Future considerations:** None recorded.

**Implementation:** Not implemented. Planned in task 1.3.10.

### D-052 Runtime speed control

**Status:** CONFIRMED

**Recorded:** 2026-12-23

**Alias:** ED-021

**Context:** [FR-PLAYER-002](../phase-1/scope.md#player-interaction) lets the player control the speed, and [FR-TIME-002](../phase-1/scope.md#simulation-time) fixes the simulated length of a tick.

**Alternatives considered:** Not recorded with the approval.

**Selected approach:** Runtime speed changes affect real-time pacing only. Simulated minutes per tick remain constant for an engine instance.

**Rationale:** Recommendation accepted. The recommendation's rationale was not recorded with the approval.

**Consequences:**

- A speed change alters only the pacing period (D-033). The calendar is unaffected.
- The allowed speed values are open ([OQ-032](../phase-1/scope.md#open-questions)).

**Affected requirements:** [FR-TIME-002, FR-TIME-003](../phase-1/scope.md#simulation-time); [FR-PLAYER-002](../phase-1/scope.md#player-interaction).

**Future considerations:** None recorded.

**Implementation:** Not implemented. Planned in task 1.3.10.

### D-053 Snapshot representation

**Status:** CONFIRMED

**Recorded:** 2026-12-23

**Alias:** ED-022

**Context:** [NFR-ARCH-004](../phase-1/scope.md#non-functional-requirements) requires immutable or otherwise safely published snapshots.

**Alternatives considered:** Not recorded with the approval.

**Selected approach:** Immutable records for simulation snapshots. Nested snapshot data must also be immutable or safely copied.

**Rationale:** Recommendation accepted. The recommendation's rationale was not recorded with the approval.

**Consequences:**

- Snapshot types are records. Collections and nested values in them are immutable or defensive copies.

**Affected requirements:** [NFR-ARCH-004](../phase-1/scope.md#non-functional-requirements).

**Future considerations:** None recorded.

**Implementation:** Not implemented. Planned in task 1.3.11.

### D-054 Snapshot publication

**Status:** CONFIRMED

**Recorded:** 2026-12-23

**Alias:** ED-023

**Context:** The architecture proposed publishing snapshots through a single volatile or atomic reference.

**Alternatives considered:** Not recorded with the approval.

**Selected approach:** AtomicReference for snapshot publication.

**Rationale:** Recommendation accepted. The recommendation's rationale was not recorded with the approval.

**Consequences:**

- Readers obtain the latest complete snapshot with one read of the reference.

**Affected requirements:** [NFR-ARCH-004](../phase-1/scope.md#non-functional-requirements).

**Future considerations:** None recorded.

**Implementation:** Not implemented. Planned in task 1.3.11.

### D-055 Snapshot publication points

**Status:** CONFIRMED

**Recorded:** 2026-12-23

**Alias:** ED-024

**Context:** Readers need current snapshots, and a failed tick must not expose partial state ([NFR-ARCH-004](../phase-1/scope.md#non-functional-requirements)).

**Alternatives considered:** Not recorded with the approval.

**Selected approach:** Publish snapshots following successful ticks and relevant command-driven changes. Publish failure status without exposing partially modified world state.

**Rationale:** Recommendation accepted. The recommendation's rationale was not recorded with the approval.

**Consequences:**

- A snapshot is published after every successful tick, and after command-driven changes such as a lifecycle or speed change. Which changes count is settled in task 1.3.11.
- On failure, readers see a FAILED status together with the last valid data (D-040).

**Affected requirements:** [NFR-ARCH-004](../phase-1/scope.md#non-functional-requirements); [FR-TIME-011](../phase-1/scope.md#simulation-time) (new).

**Future considerations:** None recorded.

**Implementation:** Not implemented. Planned in task 1.3.11.

### D-056 Initial snapshot content

**Status:** CONFIRMED

**Recorded:** 2026-12-23

**Alias:** ED-025

**Context:** [OQ-021](../phase-1/scope.md#open-questions) asks how snapshots are produced at Standard and Stress scale. No world systems exist yet.

**Alternatives considered:** Not recorded with the approval.

**Selected approach:** Lightweight engine metadata snapshots initially. Full-world snapshot strategies remain open until the relevant systems exist.

**Rationale:** Recommendation accepted. The recommendation's rationale was not recorded with the approval.

**Consequences:**

- Milestone 1.3 snapshots carry engine metadata only, such as the lifecycle state, tick and calendar time. The field list is settled in task 1.3.11.

**Affected requirements:** [NFR-ARCH-004](../phase-1/scope.md#non-functional-requirements); narrows [OQ-021](../phase-1/scope.md#open-questions).

**Future considerations:** Full-world snapshot strategies remain open until the relevant systems exist ([OQ-021](../phase-1/scope.md#open-questions)).

**Implementation:** Not implemented. Planned in task 1.3.11.

### D-057 Command rejection results

**Status:** CONFIRMED

**Recorded:** 2026-12-23

**Alias:** ED-026

**Context:** Callers, including the CLI, need to tell why a command was rejected.

**Alternatives considered:** Not recorded with the approval.

**Selected approach:** Structured command rejection results with machine-readable reason codes.

**Rationale:** Recommendation accepted. The recommendation's rationale was not recorded with the approval.

**Consequences:**

- A rejection carries a reason code that callers can branch on, for example for a full queue, an invalid state or a terminated engine. The code set is settled in task 1.3.8.

**Affected requirements:** [NFR-ARCH-010](../phase-1/scope.md#non-functional-requirements) (new).

**Future considerations:** None recorded.

**Implementation:** Not implemented. Planned in task 1.3.8.

### D-058 Command result delivery

**Status:** CONFIRMED

**Recorded:** 2026-12-23

**Alias:** ED-027

**Context:** Completing a `CompletableFuture` can run callbacks that callers attached to it.

**Alternatives considered:** Not recorded with the approval.

**Selected approach:** Command result completion must be isolated from simulation execution so caller callbacks cannot block the simulation thread. Design and test the completion-delivery mechanism carefully.

**Rationale:** Recommendation accepted. The recommendation's rationale was not recorded with the approval.

**Consequences:**

- A blocking or failing callback must not delay or fail the simulation thread.
- The delivery mechanism is designed and tested in task 1.3.8.

**Affected requirements:** [NFR-ARCH-002](../phase-1/scope.md#non-functional-requirements); [NFR-ARCH-010](../phase-1/scope.md#non-functional-requirements) (new).

**Future considerations:** None recorded.

**Implementation:** Not implemented. Planned in task 1.3.8.

### D-059 Applied command record

**Status:** CONFIRMED

**Recorded:** 2026-12-23

**Alias:** ED-028

**Context:** [OQ-020](../phase-1/scope.md#open-questions) asked whether player commands are logged with tick numbers for replay.

**Alternatives considered:** Not recorded with the approval.

**Selected approach:** Record actual applied command order and associated tick for future deterministic replay. Full replay functionality is deferred.

**Rationale:** Recommendation accepted. The recommendation's rationale was not recorded with the approval.

**Consequences:**

- The engine records each applied command with its order and the tick at which it was applied.
- Determinism tests compare these records (D-061). Milestone 1.3 builds no replay facility.

**Affected requirements:** [NFR-DET-001](../phase-1/scope.md#non-functional-requirements); narrows [OQ-020](../phase-1/scope.md#open-questions).

**Future considerations:** Full replay is deferred. No milestone is recorded for it.

**Implementation:** Not implemented. Planned in task 1.3.8.

### D-060 Random source

**Status:** CONFIRMED

**Recorded:** 2026-12-23

**Alias:** ED-029

**Context:** [NFR-DET-002](../phase-1/scope.md#non-functional-requirements) requires seeded randomness. [OQ-019](../phase-1/scope.md#open-questions) asks which generator is used and how its state is saved.

**Alternatives considered:** Not recorded with the approval.

**Selected approach:** Dedicated seeded random source abstraction. The exact persistence-compatible generator algorithm remains open.

**Rationale:** Recommendation accepted. The recommendation's rationale was not recorded with the approval.

**Consequences:**

- Simulation code draws randomness only through this abstraction.

**Affected requirements:** [NFR-DET-002](../phase-1/scope.md#non-functional-requirements); [FR-PERSIST-005](../phase-1/scope.md#persistence); narrows [OQ-019](../phase-1/scope.md#open-questions).

**Future considerations:** The persistence-compatible generator algorithm remains open ([OQ-019](../phase-1/scope.md#open-questions)).

**Implementation:** Not implemented. Planned in task 1.3.12.

### D-061 Determinism scope

**Status:** CONFIRMED

**Recorded:** 2026-12-23

**Alias:** ED-030

**Context:** [NFR-DET-001](../phase-1/scope.md#non-functional-requirements) requires determinism "where practical", and [OQ-020](../phase-1/scope.md#open-questions) asked what that allows.

**Alternatives considered:** Not recorded with the approval.

**Selected approach:** Determinism is required for the same implementation, configuration, seed and applied command sequence. Cross-platform and cross-JDK determinism guarantees remain open.

**Rationale:** Recommendation accepted. The recommendation's rationale was not recorded with the approval.

**Consequences:**

- Determinism tests repeat runs with the same implementation, configuration, seed and applied command sequence, and compare the results.

**Affected requirements:** [NFR-DET-001](../phase-1/scope.md#non-functional-requirements); [AC-003](../phase-1/scope.md#acceptance-criteria); narrows [OQ-020](../phase-1/scope.md#open-questions).

**Future considerations:** Cross-platform and cross-JDK guarantees remain open ([OQ-020](../phase-1/scope.md#open-questions)).

**Implementation:** Not implemented. Planned in task 1.3.14.

### D-062 System identifiers

**Status:** CONFIRMED

**Recorded:** 2026-12-23

**Alias:** ED-031

**Context:** Systems need identities for duplicate detection, metrics and failure reports.

**Alternatives considered:** Not recorded with the approval.

**Selected approach:** Unique stable string identifiers for simulation systems.

**Rationale:** Recommendation accepted. The recommendation's rationale was not recorded with the approval.

**Consequences:**

- Identifiers detect duplicate registrations (D-038) and key the per-system metrics (D-067).
- The identifier format rules are settled in task 1.3.4.

**Affected requirements:** [FR-TIME-007](../phase-1/scope.md#simulation-time); [FR-OBS-009](../phase-1/scope.md#observability).

**Future considerations:** None recorded.

**Implementation:** `SimulationSystem.id()` is IMPLEMENTED (task 1.3.4). `SystemSchedule.register` enforces the [identifier contract](../phase-1/systems/core-simulation-engine.md#system-identifiers) (task 1.3.5): it rejects null, blank and badly formatted identifiers, and duplicates, using the identifier that `id()` returns at registration. It does not detect an identifier that changes after registration; keeping it stable is the responsibility of the system implementation. VERIFIED by `SystemScheduleTest` and `SystemSchedulePropertyTest` in CI run 51781189762. Per-system metrics keyed by identifier (D-067) are not implemented.

### D-063 Simulation state ownership

**Status:** CONFIRMED

**Recorded:** 2026-12-23

**Alias:** ED-032

**Context:** [NFR-ARCH-002](../phase-1/scope.md#non-functional-requirements) makes the simulation thread the single writer of world state.

**Alternatives considered:** Not recorded with the approval.

**Selected approach:** Single-writer ownership of mutable simulation state.

**Rationale:** Recommendation accepted. The recommendation's rationale was not recorded with the approval.

**Consequences:**

- Only the simulation thread writes mutable simulation state. Other threads use commands and snapshots.

**Affected requirements:** [NFR-ARCH-002, NFR-ARCH-003, NFR-ARCH-004](../phase-1/scope.md#non-functional-requirements).

**Future considerations:** None recorded.

**Implementation:** Not implemented. `TickExecutor` (task 1.3.6) runs on the calling thread and enforces no single writer; ownership by the simulation thread arrives with task 1.3.7.

### D-064 Dependency wiring

**Status:** CONFIRMED

**Recorded:** 2026-12-23

**Alias:** ED-033

**Context:** The [architectural constraints](../architecture.md#architectural-constraints) exclude unnecessary frameworks and global singletons.

**Alternatives considered:** Not recorded with the approval.

**Selected approach:** Explicit constructor dependency injection without a dependency injection framework.

**Rationale:** Recommendation accepted. The recommendation's rationale was not recorded with the approval.

**Consequences:**

- Components receive their collaborators through constructors. No DI framework is added.

**Affected requirements:** [NFR-ARCH-008](../phase-1/scope.md#non-functional-requirements).

**Future considerations:** None recorded.

**Implementation:** Applied in `src/main/java/com/theworld/simulation/engine/TickExecutor.java` (task 1.3.6), which receives its clock, lifecycle and schedule through its constructor, creates none of them, and rejects a missing one (`TickExecutorTest.rejectsAMissingDependency`, CI run 51793661598). `src/main/java/com/theworld/simulation/pacing/TickPacer.java` (increment 1.3.7.2) receives its `MonotonicTimeSource` through its constructor and rejects a missing one (`TickPacerTest.rejectsAMissingTimeSource`, CI run 51813301935). `src/main/java/com/theworld/simulation/engine/SimulationEngine.java` (increment 1.3.7.3) receives its `SimulationConfig` and `MonotonicTimeSource` through its constructor and creates its lifecycle, clock, schedule, tick executor and pacer, passing each its collaborators through their constructors. It does not check its arguments itself: `SimulationClock` rejects a missing configuration and `TickPacer` a missing time source (`SimulationEngineTest.rejectsAMissingConfiguration` and `rejectsAMissingTimeSource`, CI runs 51891274944 and 51896147830). No DI framework is used. Applies to every Milestone 1.3 task.

### D-065 Simulation events

**Status:** CONFIRMED

**Recorded:** 2026-12-23

**Alias:** ED-034

**Context:** [FR-OBS-007](../phase-1/scope.md#observability) requires simulation events to be tracked.

**Alternatives considered:** Not recorded with the approval.

**Selected approach:** Lightweight immutable simulation events.

**Rationale:** Recommendation accepted. The recommendation's rationale was not recorded with the approval.

**Consequences:**

- Events are small immutable values. The engine event types are settled in task 1.3.12.

**Affected requirements:** [FR-OBS-007](../phase-1/scope.md#observability).

**Future considerations:** None recorded.

**Implementation:** Not implemented. Planned in task 1.3.12.

### D-066 Event history

**Status:** CONFIRMED

**Recorded:** 2026-12-23

**Alias:** ED-035

**Context:** [FR-OBS-010](../phase-1/scope.md#observability) requires configurable event retention, and [OQ-023](../phase-1/scope.md#open-questions) asks for its defaults.

**Alternatives considered:** Not recorded with the approval.

**Selected approach:** Bounded in-memory event history. Initial provisional capacity 1024.

**Rationale:** Recommendation accepted. The recommendation's rationale was not recorded with the approval.

**Consequences:**

- The history never exceeds its capacity.
- The capacity is a provisional default ([provisional parameters](../phase-1/scope.md#provisional-parameters)). Whether it becomes JSON configuration is open ([OQ-033](../phase-1/scope.md#open-questions)).

**Affected requirements:** [FR-OBS-007, FR-OBS-010](../phase-1/scope.md#observability); narrows [OQ-023](../phase-1/scope.md#open-questions).

**Future considerations:** None recorded.

**Implementation:** Not implemented. Planned in task 1.3.12.

### D-067 Performance metrics

**Status:** CONFIRMED

**Recorded:** 2026-12-23

**Alias:** ED-036

**Context:** [FR-OBS-009](../phase-1/scope.md#observability) requires basic performance metrics, and [NFR-DET-002](../phase-1/scope.md#non-functional-requirements) forbids simulation logic that depends on wall-clock time.

**Alternatives considered:** Not recorded with the approval.

**Selected approach:** Engine-level and per-system performance metrics. Real-time measurements must not influence simulation decisions.

**Rationale:** Recommendation accepted. The recommendation's rationale was not recorded with the approval.

**Consequences:**

- The engine measures itself, including overruns (D-033), and each system by identifier (D-062).
- No simulation decision reads a metric.

**Affected requirements:** [FR-OBS-009](../phase-1/scope.md#observability); [NFR-DET-002](../phase-1/scope.md#non-functional-requirements); narrows [OQ-023](../phase-1/scope.md#open-questions).

**Future considerations:** None recorded.

**Implementation:** Not implemented: no metrics exist yet (task 1.3.12). `TickPacer.endTick()` reports whether each tick overran (increment 1.3.7.2), but nothing counts or records overruns. The architecture rules `simulatedTimeDoesNotDependOnRealTimePacing` and `simulationSystemsAndTheirContextDoNotDependOnRealTimePacing` already keep `com.theworld.simulation.time`, `SimulationSystem` implementations and `SimulationContext` from depending on the real-time package `com.theworld.simulation.pacing` (increment 1.3.7.1, CI run 51798949957). They check direct dependencies only, not every indirect data flow.

### D-068 CLI input and output

**Status:** CONFIRMED

**Recorded:** 2026-12-23

**Alias:** ED-037

**Context:** D-001 makes a CLI the Phase 1 prototype format, and the architectural constraints exclude unnecessary frameworks.

**Alternatives considered:** Not recorded with the approval.

**Selected approach:** Standard Java input/output for the CLI, without introducing a CLI framework.

**Rationale:** Recommendation accepted. The recommendation's rationale was not recorded with the approval.

**Consequences:**

- The CLI reads standard input and writes standard output. No CLI library is added.

**Affected requirements:** [FR-PLAYER-008](../phase-1/scope.md#player-interaction) (new); [NFR-ARCH-008](../phase-1/scope.md#non-functional-requirements).

**Future considerations:** None recorded.

**Implementation:** Not implemented. Planned in task 1.3.13.

### D-069 CLI command parsing

**Status:** CONFIRMED

**Recorded:** 2026-12-23

**Alias:** ED-038

**Context:** [NFR-ARCH-001](../phase-1/scope.md#non-functional-requirements) keeps the engine independent of its presentation layer.

**Alternatives considered:** Not recorded with the approval.

**Selected approach:** Dedicated command parser separated from engine command processing.

**Rationale:** Recommendation accepted. The recommendation's rationale was not recorded with the approval.

**Consequences:**

- Text parsing lives in the presentation layer, and the engine receives typed commands only.
- The parser can be tested without an engine.

**Affected requirements:** [FR-PLAYER-008](../phase-1/scope.md#player-interaction) (new); [NFR-ARCH-001, NFR-ARCH-007](../phase-1/scope.md#non-functional-requirements).

**Future considerations:** None recorded.

**Implementation:** Not implemented. Planned in task 1.3.13.

### D-070 Application shutdown

**Status:** CONFIRMED

**Recorded:** 2026-12-23

**Alias:** ED-039

**Context:** Exiting the application must stop the engine (D-047) without waiting forever.

**Alternatives considered:** Not recorded with the approval.

**Selected approach:** Graceful application shutdown and bounded termination waiting. Initial provisional caller waiting timeout 10 seconds. Do not claim that uncooperative systems can be forcibly terminated safely.

**Rationale:** Recommendation accepted. The recommendation's rationale was not recorded with the approval.

**Consequences:**

- On exit, the application signals shutdown and waits for termination for at most the provisional timeout.
- If the wait expires, the application reports it and does not claim a forced termination. What it does next is settled in task 1.3.9.

**Affected requirements:** [NFR-ARCH-011](../phase-1/scope.md#non-functional-requirements) (new).

**Future considerations:** None recorded.

**Implementation:** Not implemented. Planned in tasks 1.3.9 and 1.3.13.

### D-071 Engine testing approach

**Status:** CONFIRMED

**Recorded:** 2026-12-23

**Alias:** ED-040

**Context:** [NFR-TEST-001](../phase-1/scope.md#non-functional-requirements) requires comprehensive automated tests, and the engine combines deterministic logic with threads and real-time pacing.

**Alternatives considered:** Not recorded with the approval.

**Selected approach:** Deterministic unit testing and controlled concurrency integration testing. Avoid relying on arbitrary sleeps for correctness tests.

**Rationale:** Recommendation accepted. The recommendation's rationale was not recorded with the approval.

**Consequences:**

- Tick logic can be tested synchronously without the simulation thread.
- Concurrency tests wait on observable conditions instead of fixed sleeps.

**Affected requirements:** [NFR-TEST-001](../phase-1/scope.md#non-functional-requirements).

**Future considerations:** None recorded.

**Implementation:** Applied so far to the tests of tasks 1.3.2 to 1.3.6 and increments 1.3.7.1 and 1.3.7.2, which are deterministic and use no threads. `TestSuiteArchitectureTest.testsDoNotSleep` rejects sleeps in tests. The `ManualMonotonicTimeSource` fixture lets pacing tests control real time; `SystemMonotonicTimeSourceIT` is the only test that reads the real monotonic clock, and its result does not depend on how much time passes (CI run 51798949957). The pacing arithmetic tests of increment 1.3.7.2, `TickPacerTest` and `TickPacerPropertyTest`, control real time with `ManualMonotonicTimeSource` and `FaultyMonotonicTimeSource`, and passed in CI run 51813301935. The synchronous tick tests of task 1.3.6 (`TickExecutorTest`, `TickExecutorComponentTest`, `TickExecutorPropertyTest` and `TickExecutorClockOverflowComponentTest`) execute ticks without the simulation thread and passed in CI run 51793661598. `SimulationEngineStartupIT` (increment 1.3.7.4) is the first concurrency integration test. It calls the engine from separate platform caller threads, releases racing callers together through latches, repeats each race 200 times, bounds every wait at 10 seconds and does not sleep; it passed in CI run 51904617833. Concurrency tests of the threaded engine arrive with tasks 1.3.7 to 1.3.9, and determinism tests with task 1.3.14.

### D-072 Testing architecture and tooling

**Status:** CONFIRMED

**Recorded:** 2026-12-25

**Context:** [NFR-TEST-001](../phase-1/scope.md#non-functional-requirements) and [D-030](#d-030-testing) call for comprehensive automated tests. The suite was a flat set of JUnit classes with mixed assertion styles, no coverage, mutation or architecture checks, and a Failsafe configuration with no tests. The owner asked for a layered testing architecture with independently runnable levels, standard techniques, quality gates and canonical documentation.

**Alternatives considered:**

| Option | Summary | Why not selected |
|---|---|---|
| JUnit tags for levels | Annotate classes with `@Tag("unit")` and similar, and filter by tag | A missing tag silently drops a class from its level. Suffixes decide the runner (Surefire or Failsafe) as well, and an ArchUnit rule can enforce them. |
| jqwik for property tests | jqwik 1.10.2 with an `org.junit.platform:*` exclusion so it runs on JUnit Platform 6 | Its engine prints a maintainer message on every run telling AI agents not to use the library. The owner chose plain JUnit instead. |
| `archunit-junit5` | ArchUnit's own JUnit engine with `@ArchTest` fields | Built against JUnit Platform 1.x. The plain `archunit` library called from Jupiter tests needs no second engine. |
| Coverage gate in a profile only | Run the JaCoCo check only on request | Coverage would erode between explicit runs. The check is cheap enough for every `verify`. |
| Mutation testing on every build | Run PIT inside `verify` and on every pull request | Slower feedback on every change, and PIT needs Maven itself on JDK 25. It runs in a profile and a weekly workflow instead. |

**Selected approach:** The architecture in the [testing strategy](../testing/testing-strategy.md):

- Seven test levels, identified by class-name suffix: `*Test`, `*ComponentTest`, `*PropertyTest` and `*ArchitectureTest` on Surefire; `*IT`, `*SystemIT` and `*E2EIT` on Failsafe. Each level has a Maven profile.
- AssertJ as the only assertion library.
- Property-based tests through a small seeded generator in test code (`com.theworld.testing.PropertyCheck`), with no property-testing library.
- ArchUnit rules for package dependencies, cycles, determinism, logging and the test suite's own conventions.
- A JaCoCo line and branch gate of 95% on every `verify`.
- PIT mutation testing in the `mutation` and `full` profiles and in a weekly workflow, with a threshold in `pom.xml`.
- CI that fails when any required test category runs no tests.

**Rationale:** Recommendation accepted: suffixes make every class's level and runner visible and checkable; each tool was checked for compatibility with Java 25, JUnit 6 and the enforcer rules before adoption; and expensive checks run where they do not slow down pull requests. For property testing, the owner chose plain JUnit over jqwik once the jqwik maintainer's message was found, which matched the recommendation.

**Benefits:**

- Any level can be run on its own, and the levels together run every test exactly once.
- Determinism and architecture rules are enforced by the build rather than by review.
- Property tests are reproducible by default, because the seed is fixed.

**Trade-offs:**

- Property failures are not shrunk automatically. The failing sample and seed are reported instead.
- PIT needs Maven to run on JDK 25, because it does not use toolchains.
- Test-only dependencies grow by AssertJ, ArchUnit, JaCoCo and PIT.

**Consequences:**

- Failsafe runs only `*IT` classes. The `IT*` and `*ITCase` patterns are no longer used.
- `ConfigLoaderTest` became `ConfigLoaderIT`, and `MainLoggingTest` became `ApplicationStartupSystemIT`. The placeholder `MainTest` was removed.
- `PackagedApplicationE2EIT` tests the packaged jar in a separate JVM, including the exit status 1 path that cannot be tested in-process.
- `SimulationClock` gained a package-private constructor that starts from a given tick count, so overflow can be tested without billions of ticks.
- The testing strategy moved from the Phase 1 scope to its own document. The invariants and acceptance criteria stay in the scope.

**Affected requirements:** [NFR-TEST-001](../phase-1/scope.md#non-functional-requirements): the levels and gates that satisfy it are defined. [OQ-025](../phase-1/scope.md#open-questions) stays open; no benchmark tool was adopted.

**Future considerations:** Deferred tools and techniques, with what brings each in, are listed in the [testing strategy](../testing/testing-strategy.md#deferred-capabilities).

**Implementation:** IMPLEMENTED in `pom.xml`, `src/test/`, `.github/workflows/ci.yml`, `.github/workflows/mutation.yml` and `.github/scripts/summarize_tests.py`. CI run 51763233423 succeeded on `8c6eb94`, which verifies the test levels, the coverage gate, the test summary and the report upload. Mutation testing has run only locally, with the results recorded in the [testing strategy](../testing/testing-strategy.md#coverage-and-mutation); the weekly mutation workflow has not run yet.

### D-073 Test source layout

**Status:** CONFIRMED

**Recorded:** 2026-12-26

**Context:** Every package folder under `src/test/java` mixed test classes of every level with fixtures and fakes; `simulation/engine/` held 11 test classes and 6 helpers. The owner found the test side cluttered and asked for a planned structure that separates the kinds of tests, and the helpers, physically. Tests and fixtures rely on package-private access, so they must keep the production packages.

**Alternatives considered:**

| Option | Summary | Why not selected |
|---|---|---|
| B — Three roots by role | `src/test/java` for every Surefire level, `src/integrationTest/java` for every Failsafe level, `src/testFixtures/java` for helpers | Unit, component and property tests would still share folders |
| C — Grouped roots | Unit and component together, then property, architecture, the Failsafe levels and fixtures | The groupings are judgment calls that drift as levels are added |
| Sub-packages per level | For example `com.theworld.simulation.engine.property` | Breaks the package-private access that tests and fixtures rely on, and would force wider production visibility |
| One shared resources root | Keep `src/test/resources` for every level | The owner chose to split the resources per level as well |

**Selected approach:**

- Eight test source roots under `src/test`, named after the Maven profiles: `unit`, `component`, `property`, `architecture`, `integration`, `system`, `e2e` and `fixtures`. Each has a `java/` folder and, when needed, a `resources/` folder. Test classes keep the production packages.
- A test class lives in the root of its suffix, matched most specific first: `FooComponentTest` belongs in `component`, not `unit`. Every class without a test suffix lives in `fixtures`, even when only one level uses it. A test of a fixture is a test, so `PropertyCheckTest` lives in `unit`.
- A resource lives in the resources folder of the level whose tests read it. A resource that several levels or the test runtime need, such as `logback-test.xml`, lives in `fixtures`. No resource path appears in more than one root.
- `src/test/java` and `src/test/resources` are removed. `pom.xml` sets `src/test/unit/java` as the test source directory, adds the other seven Java roots with `build-helper-maven-plugin`, and lists the resources folder of every root.
- Four rules in `TestSuiteArchitectureTest` enforce the layout: `src/test` holds only the eight root folders, each holding only `java/` and `resources/`; every test file has its root's suffix; no fixture file ends in `Test` or `IT`; and no resource path appears in two roots.
- The suffixes, runners and profiles of [D-072](#d-072-testing-architecture-and-tooling) are unchanged. The folder must agree with the suffix.

**Rationale:** Recommendation accepted for the roots: the folder is the level, matching the profile names one to one; packages, runners and test code stay unchanged, because files are only moved; and the build enforces every rule. For resources, the owner chose to split them per level, against the recommendation to keep one shared root, without stating a reason.

**Benefits:**

- Each folder holds one kind of test class, or only helpers.
- Package-private access, the runners and the profiles are unchanged, and no test code changes.
- A misplaced file fails the build.

**Trade-offs:**

- Eight roots, and one more build plugin.
- The tests of one class are spread across up to four roots, so seeing them together needs IDE navigation.
- The resource split is organizational only. Every root is copied into the same `target/test-classes`, so any test can still load any resource.
- Some roots are small: `system` and `e2e` hold one class each.

**Consequences:**

- The 40 Java files and 13 resource files under `src/test` move with unchanged contents.
- `TestSuiteArchitectureTest` gains four rules that read the source tree, located through a `theworld.basedir` system property set by Surefire.
- The testing strategy, CONTRIBUTING, the README source tree, the architecture document, the roadmap's key-file paths, `.claude/rules/testing.md` and the `world-testing` skill describe the new layout once it is implemented.

**Affected requirements:** [NFR-TEST-001](../phase-1/scope.md#non-functional-requirements): what is tested does not change; the suite that satisfies it is organized by level. Builds on [D-072](#d-072-testing-architecture-and-tooling).

**Future considerations:** None recorded.

**Implementation:** IMPLEMENTED in `pom.xml` and `src/test/`, and enforced by the four layout rules in `TestSuiteArchitectureTest`, each of which was seen failing against a deliberately misplaced file in a copy of the repository. Observed locally on 2026-12-26: `./mvnw -B verify` ran 545 Surefire and 18 Failsafe tests with no failures, the coverage gate was met, and each of the seven category profiles ran its own level, 563 tests in total. A local `./mvnw -B verify -Pmutation` run by the owner on 2026-12-26 killed 140 of 140 mutants, with none lacking coverage. VERIFIED in CI run 51885774995 on `b33eab9`, which ran 545 Surefire and 18 Failsafe tests with no failures. In that run, `TestSuiteArchitectureTest` passed 8 tests, including the four layout rules `theTestSourceTreeHasOnlyTheLevelRootsWithJavaAndResourcesFolders`, `everyTestClassLivesInTheRootOfItsSuffix`, `fixturesHoldNoTestClasses` and `noResourcePathIsInMoreThanOneRoot`. Its JaCoCo report shows 98.46% line coverage (256 of 260) and 100% branch coverage (115 of 115).

### D-074 Typed rejection reasons

**Status:** CONFIRMED

**Recorded:** 2026-12-26

**Context:** The 38 exception messages the project defines are string literals at 39 throw sites in `src/main`, and the tests repeat them, for example the `SystemSchedule` identifier rules as private constants in four test classes. The owner asked for each message to live in one place, without redundancy between tests and production code.

**Alternatives considered:**

| Option | Summary | Why not selected |
|---|---|---|
| A — Production constants | Each class declares its messages as constants, and tests assert against them | Message assertions become circular: a reworded or mistyped message still passes. Cross-package uses would need public constants. |
| B — Test-side fixture | One expected-messages fixture per package, used by all its tests; production keeps its literals | Recommended, but the owner chose typed reasons. The copy between production and tests would remain. |
| Narrower scope | Only the simulation packages, or only `com.theworld.simulation.engine` first | The owner chose to migrate every package, configuration included |
| One central catalogue | A single enum in a shared package listing every reason | That package would hold knowledge of every other package, and every new rule would edit the same file |
| Throw site picks the type | The throw site chooses `RejectedArgumentException` or `RejectedStateException` for a reason | The owner chose reasons that declare their kind and create their own exception |
| Text asserted only where users see it | No test pins the non-user-facing message texts | The owner chose one catalogue test per enum that pins every message |

**Selected approach:**

- A new package, `com.theworld.validation`, depends on no other application package. It holds:
  - `RejectionKind` (`ARGUMENT`, `STATE`);
  - `RejectionReason`, with `message()`, `kind()`, and the default methods `exception()` and `exception(String detail)`;
  - `RejectedArgumentException`, which extends `IllegalArgumentException`, and `RejectedStateException`, which extends `IllegalStateException`. Both expose `reason()`, and their constructors are package-private.
- One public enum per enforcing class, in that class's package, implements `RejectionReason`: ten enums with 39 reasons, covering every message in `config` and `simulation`. Each constant declares its kind and its stable statement. A per-call value goes in the detail, so every message text stays as it is today.
- Every throw site uses `REASON.exception()` or `REASON.exception(detail)`. The reason decides the exception type.
- Architecture rules:
  - `config` may depend only on `config` and `validation`;
  - `simulation` may depend only on `simulation`, `config` and `validation`;
  - `validation` depends on no other application package;
  - no class outside `validation` constructs an `IllegalArgumentException` or `IllegalStateException`.
- Tests assert a rejection's exact type and its reason through a shared fixture, `Rejections`. Message text is asserted only in one catalogue test per enum, which pins every reason's kind and message, and where the message is user-facing, in `ConfigLoaderIT` and `PackagedApplicationE2EIT`.
- JDK exceptions, such as `ArithmeticException` from `Math.multiplyExact`, are out of scope.

**Rationale:**

- Typed reasons were chosen by the owner over the recommended test-side fixture (B), to keep each message in one place without redundancy between tests and production code.
- The owner chose to include configuration, against the recommendation to limit the change to the simulation packages, without stating a reason.
- Per-class enums: recommendation accepted. Each message lives beside the code that enforces it, and the packages stay independent.
- The owner chose reasons that create their own exception over the recommended throw-site choice, so that a throw site cannot pair a reason with the wrong type.
- The owner chose catalogue tests over the recommendation to assert text only where users see it, so that a typo in any message fails the build.

**Benefits:**

- Each message exists once in `src/main`, and tests no longer repeat it.
- The compiler and an architecture rule ensure that every enforced rule goes through its reason.
- Callers can branch on `reason()` instead of parsing text.
- The documented exception types are unchanged, so `Main` and existing callers keep working.

**Trade-offs:**

- Four shared types and ten enums are added, and every throw site and about 21 test classes change.
- Each message text still appears twice: in its enum and in its catalogue test.
- Two architecture rules are widened to admit the new package.

**Consequences:**

- `ArchitectureTest` gains the four rules above, replacing `configurationDependsOnNoOtherApplicationPackage` and `simulationDependsOnlyOnSimulationAndConfigurationTypes`.
- The exception-testing rule in the [testing strategy](../testing/testing-strategy.md#implementation-standards), CONTRIBUTING, `.claude/rules/testing.md` and the `world-testing` skill becomes: assert the exact type and the reason, and the text only in catalogue tests and for user-facing messages.
- PIT also mutates `com.theworld.validation`.
- The [engine specification](../phase-1/systems/core-simulation-engine.md) names the reason of each documented rejection once implemented.

**Affected requirements:** None changed. Builds on [D-072](#d-072-testing-architecture-and-tooling).

**Future considerations:** Whether command rejection results ([D-057](#d-057-command-rejection-results)) reuse `RejectionReason` is decided in task 1.3.8.

**Implementation:** IMPLEMENTED in `e6147b8`; the RED tests were written before the production code. It adds `src/main/java/com/theworld/validation/` with `RejectionKind`, `RejectionReason`, `RejectedArgumentException` and `RejectedStateException`; the ten reason enums, 39 reasons in all, beside their enforcing classes in `com.theworld.config`, `com.theworld.simulation.engine`, `com.theworld.simulation.pacing` and `com.theworld.simulation.time`; throw sites that use only `REASON.exception()` or `REASON.exception(detail)`; the `Rejections` fixture in `src/test/fixtures/java/com/theworld/testing/`; and `com.theworld.validation` among PIT's target classes in `pom.xml`. No message text changed. The rejections and their reasons are listed in the [engine specification](../phase-1/systems/core-simulation-engine.md#rejections).

VERIFIED in CI run 51896147830 on the documentation-only commit `c8d08c6`, whose source tree is that of `e6147b8`. It ran 655 Surefire and 18 Failsafe tests with no failures, errors or skipped tests:

- The exception types: `RejectionReasonTest`, 8 tests, checks that an argument reason creates a `RejectedArgumentException` and a state reason a `RejectedStateException`, that each exposes its reason, that the message is the reason's message with the detail appended, and that a null reason or detail is rejected.
- The catalogue: one test class per enum, `<Enum>Test`, in the unit root. Each has `declaresExactlyTheCataloguedReasons` and a parameterized `hasItsKindAndMessage` that pins every reason's kind and message text, 49 tests in all: `ConfigLoaderRejectionTest` 3, `SimulationConfigRejectionTest` 3, `EngineLifecycleRejectionTest` 6, `SimulationContextRejectionTest` 7, `SystemScheduleRejectionTest` 7, `TickExecutorRejectionTest` 6, `TickPacerRejectionTest` 6, `SimulationCalendarRejectionTest` 2, `SimulationClockRejectionTest` 3 and `SimulationDateTimeRejectionTest` 6.
- The migrated tests: 21 test classes assert each rejection's exact type and reason through `Rejections.assertRejected` or `assertRejection`. The user-facing configuration messages are still asserted exactly, in `ConfigLoaderIT` and `PackagedApplicationE2EIT`.
- The architecture rules: `ArchitectureTest`, 15 tests, passed `configurationDependsOnlyOnConfigurationAndValidationTypes`, `simulationDependsOnlyOnSimulationConfigurationAndValidationTypes`, `validationDependsOnNoOtherApplicationPackage` and `onlyValidationConstructsIllegalArgumentAndIllegalStateExceptions`.
- Coverage: the JaCoCo report in the run's `test-reports` artifact shows 99.00% line coverage (396 of 400) and 100% branch coverage (119 of 119). Every class in `com.theworld.validation` and every reason enum is fully covered; the 4 uncovered lines are in `Main`.
- The seven category profiles, run locally on `c8d08c6` on 2026-12-26, ran 537, 56, 39, 23, 14, 1 and 3 tests, the same 673 tests as CI.

Mutation testing, a local result only: a `./mvnw -B verify -Pmutation` run reported by the owner on 2026-12-26, on the working tree then committed as `e6147b8`, killed 168 of 168 mutants, with none lacking coverage. Four are in `com.theworld.validation` and 20 in the reason enums, two each. The report in `target/pit-reports/` predates the commit by five minutes, and its mutant line numbers match it. The mutation workflow has not run yet.

Increment 1.3.7.4 added no reasons. A repeated `SimulationEngine.start()` is rejected with `EngineLifecycleRejection.CANNOT_START`, and a registration after startup with `SystemScheduleRejection.FROZEN`, each raised by the component that enforces the rule. The startup tests assert both through the `Rejections` fixture, and passed in CI run 51904617833. A local mutation run by the owner on 2026-12-26 on the source tree of `dd74778` detected 176 of 176 mutants, including those in `com.theworld.validation` and the reason enums.

## Recording new decisions

**PROPOSED.** This process is a recommendation awaiting approval.

- **Next ID:** A new decision takes the next unused ID, starting at D-032. IDs are never reused.
- **Entry:** Add a summary row and a `### D-0NN Topic` section with the same fields as above: status, selected approach, rationale, consequences, future considerations, related requirements and implementation.
- **Rationale:** Record the rationale when the decision is made, not afterwards. Do not label it "Inferred:" unless it really is a reconstruction.
- **Changing a decision:** Do not rewrite the old entry. Add a new entry that supersedes it, and mark the old entry as superseded with a link to the new one. Keep the old entry's text.
- **Same change:** Update the [Phase 1 scope](../phase-1/scope.md) and any other affected documents in the same change, including requirements, open questions and the [roadmap](../roadmap.md).
- **Statuses:** A decision starts as CONFIRMED once approved. Record an implementation status only when the repository evidence supports it.
